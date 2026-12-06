"""Build an exact Fabric target from upstream sources and the port's patches."""
import argparse
import io
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parent
sys.path.insert(0,str(ROOT/'tools'))
from inputs import BUILD, LOCK, core_inputs, dependencies, fetch
from class_strings import constants
from compiled_english import apply_recipes
from legacy import mappings, remap
from materialize import materialize
from package_resources import resources, writejar


def java_tools():
    home = os.environ.get('JAVA_HOME')
    def find(name):
        exe = name+'.exe' if os.name=='nt' else name
        return str(Path(home)/'bin'/exe) if home else shutil.which(exe)
    java,javac = find('java'),find('javac')
    if not java or not javac:raise SystemExit('A JDK is needed. Set JAVA_HOME to your Java 25 JDK.')
    return java,javac


def merge_api(bundle, dest):
    if dest.exists():return
    classes={}
    with zipfile.ZipFile(bundle) as official:
        for part in official.namelist():
            if part.endswith('.jar'):
                with zipfile.ZipFile(io.BytesIO(official.read(part))) as module:
                    for file in module.namelist():
                        if file.endswith('.class'):classes.setdefault(file,module.read(file))
    writejar(dest,classes)


def restore_english_recipes(classes):
    # javac stores concatenated messages as invokedynamic recipes rather than source literals.
    translations=json.loads((BUILD/'translation.json').read_text(encoding='utf-8'))
    recipes={}
    for name,code in classes.items():
        cls=name[:-6].split('$')[0].replace('/fabric/client/','/client/')
        table=translations.get(cls)
        if not table:
            continue
        for entry in constants(code):
            if entry is None or entry[0]!=1:
                continue
            value=entry[1]
            if '\x01' not in value and '\x02' not in value:
                continue
            key=hashlib.sha256(value.encode('utf-8','surrogatepass')).hexdigest()
            if key in table:
                recipes.setdefault(cls,{})[value]=table[key]
    return apply_recipes(classes,recipes)


def build(version, base, original, prepare_only):
    print('Preparing Minecraft '+version,flush=True)
    java,javac=java_tools()
    target=BUILD/version
    target.mkdir(parents=True,exist_ok=True)
    client, libs, api_bundle, tool, mojang=dependencies(version)
    tool_jars=list(tool.values())
    merged=target/'api-raw.jar'
    merge_api(api_bundle,merged)
    game=client
    api=merged
    if version=='1.21.11':
        names=mappings(target,tool_jars,fetch(LOCK['intermediary']),mojang,java)
        game=target/'game-named.jar'
        inter=target/'game-intermediary.jar'
        for dest,ns in [(game,'named'),(inter,'intermediary')]:
            if not dest.exists():remap(client,dest,names,'official',ns,libs,tool_jars,java)
        api=target/'fabric-api-named.jar'
        if not api.exists():remap(merged,api,names,'intermediary','named',[inter,*libs],tool_jars,java)
    paths=materialize(version,base,target/'src',game)
    if prepare_only:
        print('Generated sources under '+str(target/'src'));return
    widened=target/'compile-access.jar'
    subprocess.run([java,'-cp',str(tool['asm']),str(ROOT/'tools/Widen.java'),str(widened),str(game)],check=True)
    deps=[widened,game,*libs,api,tool['sponge-mixin'],tool['fabric-loader'],tool['annotations']]
    classes=target/'classes'
    if classes.exists():shutil.rmtree(classes)
    classes.mkdir()
    # An argument file works around the Windows CreateProcess command line size limit.
    arguments=['-proc:none','-encoding','UTF-8','--release','21' if version=='1.21.11' else '25',
               '-cp',os.pathsep.join(map(str,deps)),'-d',str(classes),*map(str,paths)]
    args_file=target/'javac.args'
    args_file.write_text('\n'.join('"'+x.replace('\\','\\\\').replace('"','\\"')+'"' for x in arguments),encoding='utf-8')
    subprocess.run([javac,'-J-Xmx1400m','-J-Dfile.encoding=UTF-8','@'+str(args_file)],check=True)
    entries={f.relative_to(classes).as_posix():f.read_bytes() for f in classes.rglob('*.class')}
    entries=restore_english_recipes(entries)
    if version=='1.21.11':
        named=target/'mod-named.jar'
        writejar(named,entries)
        prod=target/'mod-intermediary.jar'
        remap(named,prod,names,'named','intermediary',deps,tool_jars,java,True)
        with zipfile.ZipFile(prod) as archive:entries={n:archive.read(n) for n in archive.namelist() if n.endswith('.class')}
    files=resources(version,original,ROOT/'voices')
    extras=ROOT/'resources'
    if extras.is_dir():
        files.update({p.relative_to(extras).as_posix():p.read_bytes() for p in extras.rglob('*') if p.is_file()})
    out=ROOT/'dist'/('Borya-English-Fabric-'+version+'.jar')
    out.parent.mkdir(exist_ok=True)
    writejar(out,{**files,**entries})
    print('Built '+str(out),flush=True)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('versions',nargs='*',help='Minecraft versions. Omit to build all five.')
    parser.add_argument('--prepare',action='store_true',help='Generate the per-target Java sources without compiling.')
    options=parser.parse_args()
    versions=options.versions or list(LOCK['targets'])
    if any(v not in LOCK['targets'] for v in versions):parser.error('Supported versions: '+', '.join(LOCK['targets']))
    BUILD.mkdir(exist_ok=True)
    base,original=core_inputs()
    for version in versions:build(version,base,original,options.prepare)
