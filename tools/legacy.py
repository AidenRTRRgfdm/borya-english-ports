"""Bridge Mojang and Fabric namespaces for the obfuscated 1.21.11 release."""
from pathlib import Path
import os
import subprocess
import zipfile


def loom_names(joined, output):
    """Apply Loom's layered mapping conventions to the joined Tiny v2 map."""
    with joined.open(encoding='utf-8') as src, output.open('w',encoding='utf-8',newline='\n') as dest:
        dest.write(next(src))
        in_class = False
        for line in src:
            parts = line.lstrip('\t').rstrip('\n').split('\t')
            kind = parts[0]
            if kind == 'c':
                in_class = bool(parts[2])
            if not in_class:
                continue
            official,intermediary,named = parts[-3:]
            if not intermediary:
                if kind != 'm' or official not in ('<init>', '<clinit>'):
                    continue
                intermediary = official
            if not named or named.startswith(('access$', 'this$', 'val$this$', 'lambda$')):
                named = intermediary
            parts[-2:] = [intermediary, named]
            dest.write(('' if kind == 'c' else '\t') + '\t'.join(parts) + '\n')


def mappings(directory, jars, intermediary, mojang, java):
    output = directory/'mappings.tiny'
    if not output.exists():
        raw = directory/'intermediary.tiny'
        with zipfile.ZipFile(intermediary) as archive:
            raw.write_bytes(archive.read('mappings/mappings.tiny'))
        joined = directory/'joined.tiny'
        subprocess.run([java,'-cp',os.pathsep.join(map(str,jars)),str(Path(__file__).with_name('JoinMappings.java')),
                        str(raw),str(mojang),str(joined)], check=True)
        temporary = output.with_suffix('.tmp')
        loom_names(joined, temporary)
        temporary.replace(output)
    return output


def remap(source, dest, names, from_ns, to_ns, classpath, jars, java, mixin=False):
    temporary = dest.with_name(dest.stem+'.part.jar')
    temporary.unlink(missing_ok=True)
    command = [java, '-Xmx1G', '-cp',os.pathsep.join(map(str,jars)),
               'net.fabricmc.tinyremapper.Main',str(source),str(temporary),str(names),from_ns,to_ns,
               *map(str,classpath),'--ignoreConflicts']
    if mixin:
        command.append('--mixin')
    subprocess.run(command,check=True)
    temporary.replace(dest)
