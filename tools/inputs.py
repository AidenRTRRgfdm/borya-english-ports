"""Fetch pinned upstream material and apply the source overlay."""
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import hashlib
import json
import shutil
import subprocess
import zipfile
from class_strings import constants

ROOT = Path(__file__).resolve().parents[1]
BUILD = ROOT/'.build'
CACHE = BUILD/'downloads'
LOCK = json.loads((ROOT/'inputs.lock.json').read_text(encoding='utf-8'))


def fetch(entry):
    name = entry.get('name') or entry['url'].split('/')[-1]
    algorithm = 'sha256' if 'sha256' in entry else 'sha1'
    expected = entry.get(algorithm)
    # A content-addressed directory also distinguishes same-named libraries from different hosts.
    key = expected or entry['commit']
    path = CACHE/key/name
    path.parent.mkdir(parents=True,exist_ok=True)
    def good(file):
        if not file.is_file():
            return False
        with file.open('rb') as stream:
            return expected is None or hashlib.file_digest(stream,algorithm).hexdigest()==expected
    if good(path):
        return path
    temporary = path.with_suffix(path.suffix+'.part')
    subprocess.run(['curl','--fail','--silent','--show-error','--location','--retry','3',
                    '--output',str(temporary),entry['url']],check=True)
    if not good(temporary):
        temporary.unlink(missing_ok=True)
        raise RuntimeError('Downloaded file failed integrity verification: '+name)
    temporary.replace(path)
    return path


def core_inputs():
    source = fetch(LOCK['source'])
    original = BUILD/'original.jar'
    with zipfile.ZipFile(fetch(LOCK['original'])) as archive:
        jar = archive.read('mods/mcfriend-1.0.0.jar')
    if hashlib.sha256(jar).hexdigest()!=LOCK['originalJarSha256']:
        raise RuntimeError('Unexpected English release contents')
    original.write_bytes(jar)
    src = BUILD/'base'
    # Reconstruct only the selected upstream source roots.
    files = {}
    hashes = []
    with zipfile.ZipFile(source) as archive:
        for name in archive.namelist():
            if not name.endswith('.java'):
                continue
            rel = name.split('/',1)[1]
            for prefix in ('common/src/main/java/','loaders/fabric-1.21.1/src/main/java/'):
                if rel.startswith(prefix):
                    data = archive.read(name)
                    hashes.append((rel,hashlib.sha256(data).hexdigest()))
                    files[rel[len(prefix):]] = data.decode('utf-8').replace('\r\n','\n')
    fingerprint = hashlib.sha256(json.dumps(sorted(hashes),separators=(',',':')).encode()).hexdigest()
    if fingerprint!=LOCK['source']['treeSha256']:
        raise RuntimeError('Upstream Java source does not match the pinned tree')
    for name in json.loads((ROOT/'removed.json').read_text()):
        del files[name]
    for patch in (ROOT/'overlay').rglob('*.json'):
        name = patch.relative_to(ROOT/'overlay').with_suffix('.java').as_posix()
        spec = json.loads(patch.read_text(encoding='utf-8'))
        before = files[name]
        if hashlib.sha256(before.encode()).hexdigest()!=spec['before']:
            raise RuntimeError('Wrong base for '+name)
        for i,j,text in reversed(spec['edits']):
            before = before[:i]+text+before[j:]
        if hashlib.sha256(before.encode()).hexdigest()!=spec['after']:
            raise RuntimeError('Patch failed: '+name)
        files[name] = before
    for path in (ROOT/'src/main/java').rglob('*.java'):
        files[path.relative_to(ROOT/'src/main/java').as_posix()] = path.read_text(encoding='utf-8')
    if src.exists():
        shutil.rmtree(src)
    for name,value in files.items():
        path=src/name
        path.parent.mkdir(parents=True,exist_ok=True)
        path.write_text(value,encoding='utf-8',newline='\n')
    index = json.loads((ROOT/'tools/english-index.json').read_text(encoding='utf-8'))
    texts = {}
    pools = {}
    with zipfile.ZipFile(original) as archive:
        for cls, entries in index.items():
            texts[cls] = {}
            for key,(binary,offset) in entries.items():
                if binary not in pools:
                    pools[binary] = constants(archive.read(binary+'.class'))
                typ,val = pools[binary][offset]
                if typ!=1:raise ValueError(binary+' has a bad string index')
                texts[cls][key] = val
    (BUILD/'translation.json').write_text(json.dumps(texts,ensure_ascii=True),encoding='utf-8')
    return src,original


def dependencies(version):
    target = LOCK['targets'][version]
    meta = json.loads(fetch(target['metadata']).read_text(encoding='utf-8'))
    client = fetch(dict(meta['downloads']['client'],name=version+'-client.jar'))
    libraries = []
    seen = set()
    for lib in meta['libraries']:
        # Native binaries are needed by the game launcher, never by javac.
        name = lib['name']
        if ':natives-' in name or name in seen:
            continue
        seen.add(name)
        artifact = lib['downloads'].get('artifact')
        if artifact:
            libraries.append(artifact)
    with ThreadPoolExecutor(max_workers=6) as pool:
        libfiles = list(pool.map(fetch,libraries))
    tools = {k:fetch(e) for k,e in LOCK['tools'].items()}
    mojang = fetch(dict(meta['downloads']['client_mappings'],name='1.21.11-client.txt')) if 'client_mappings' in meta['downloads'] else None
    return client,libfiles,fetch(target['api']),tools,mojang
