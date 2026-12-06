"""Save local edits made in .build/base back into the tracked source overlay."""
import difflib
import hashlib
import json
from pathlib import Path
import shutil
import zipfile
from inputs import ROOT, BUILD, LOCK, fetch


def changes(before, after):
    original=before.splitlines(keepends=True)
    edited=after.splitlines(keepends=True)
    offsets=[0]
    for line in original:
        offsets.append(offsets[-1]+len(line))
    out=[]
    for tag,i,j,k,l in difflib.SequenceMatcher(None,original,edited,autojunk=False).get_opcodes():
        if tag=='equal':continue
        a,b=''.join(original[i:j]),''.join(edited[k:l])
        prefix,suffix=0,0
        while prefix<min(len(a),len(b)) and a[prefix]==b[prefix]:
            prefix+=1
        while suffix<min(len(a),len(b))-prefix and a[-suffix-1]==b[-suffix-1]:
            suffix+=1
        out.append([offsets[i]+prefix,offsets[j]-suffix,b[prefix:len(b)-suffix]])
    return out


def save_json(path,value):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(value,ensure_ascii=False,indent=1)+'\n',encoding='utf-8',newline='\n')


def main():
    base=BUILD/'base'
    if not (base/'net/donila/friend/McFriend.java').is_file():
        raise SystemExit('Prepare the shared source first with python3 build.py --prepare 26.3.')
    upstream={}
    with zipfile.ZipFile(fetch(LOCK['source'])) as z:
        for name in z.namelist():
            for prefix in ('common/src/main/java/','loaders/fabric-1.21.1/src/main/java/'):
                if name.endswith('.java') and name.split('/',1)[1].startswith(prefix):
                    upstream[name.split('/',1)[1][len(prefix):]]=z.read(name).decode('utf-8').replace('\r\n','\n')
    edited={file.relative_to(base).as_posix():file for file in base.rglob('*.java')}
    added=ROOT/'src/main/java'
    overlay=ROOT/'overlay'
    expected=set()
    for key,path in edited.items():
        if key not in upstream:
            dest=added/key
            dest.parent.mkdir(parents=True,exist_ok=True)
            shutil.copyfile(path,dest)
            expected.add(dest)
            continue
        a,b=upstream[key],path.read_text(encoding='utf-8')
        if a==b:continue
        dest=(overlay/key).with_suffix('.json')
        sha=lambda s:hashlib.sha256(s.encode()).hexdigest()
        save_json(dest,{'before':sha(a),'after':sha(b),'edits':changes(a,b)})
        expected.add(dest)
    for sub,pattern in [(added,'*.java'),(overlay,'*.json')]:
        for file in sub.rglob(pattern):
            if file not in expected:file.unlink()
    save_json(ROOT/'removed.json',sorted(upstream.keys()-edited.keys()))
    print('Saved the source overlay. Review changes with git diff.')


if __name__=='__main__':main()
