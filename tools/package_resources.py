"""Assemble version-specific resource files and compiled mod classes."""
from pathlib import Path
import json, zipfile, io, sys, shutil
from compiled_english import apply_recipes
VERSIONS=['1.21.11','26.1','26.1.2','26.2','26.3']
def dump(x):return (json.dumps(x,ensure_ascii=False,indent=2)+'\n').encode()
def resources(v,original,voices):
    with zipfile.ZipFile(original) as z:
        files={n:z.read(n) for n in z.namelist() if not n.endswith(('.class','/')) and not n.startswith('META-INF/')}
    main=json.loads(files['fabric.mod.json'])
    legacy = v == '1.21.11'
    release = '1.1.1' if legacy else '1.1.0'
    main.update(version=release+'+mc'+v, name='Borya English',contributors=['snixxyy (English translation)','Unofficial version port'])
    main['entrypoints']={'main':['net.donila.friend.fabric.McFriendFabric'],'client':['net.donila.friend.fabric.McFriendClientFabric']}
    main['depends'].update(minecraft='='+v,java='>=21' if legacy else '>=25',fabricloader='>=0.19.5' if legacy else '>=0.20.1')
    files['fabric.mod.json']=dump(main)
    cc=json.loads(files['mcfriend.client.mixins.json'])
    cc['client']=[n for n in cc['client'] if n!='ModelHeads']+['GraphicsStateAccess']
    files['mcfriend.client.mixins.json']=dump(cc)
    for n in list(files):
        if n.startswith('assets/mcfriend/models/item/') and n.endswith('.json'):
            key=Path(n).stem;files[f'assets/mcfriend/items/{key}.json']=dump({'model':{'type':'minecraft:model','model':'mcfriend:item/'+key}})
    gauge='assets/mcfriend/models/item/gauge.json'
    model=json.loads(files[gauge])
    model['textures']['layer0']='minecraft:item/clock_00'
    files[gauge]=dump(model)
    lang=json.loads(files['assets/mcfriend/lang/en_us.json'])
    lang.update({'entity.mcfriend.fun_borya':'Fun Borya','key.category.mcfriend.main':'Borya'})
    lines=[l for l in json.loads((voices/'dialogue.json').read_text()) if VERSIONS.index(l['since'])<=VERSIONS.index(v)]
    files['assets/mcfriend/dialogue.json']=dump(lines)
    sounds=json.loads(files['assets/mcfriend/sounds.json'])
    for l in lines:
        sid=l['id'];subtitle='subtitles.mcfriend.dialogue.'+sid
        sounds['dialogue.'+sid]={'subtitle':subtitle,'sounds':['mcfriend:dialogue/'+sid]}
        lang[subtitle]='Borya: '+l['text']
        files['assets/mcfriend/sounds/dialogue/'+sid+'.ogg']=(voices/'ogg'/(sid+'.ogg')).read_bytes()
    files['assets/mcfriend/lang/en_us.json']=dump(lang)
    files['assets/mcfriend/sounds.json']=dump(sounds)
    return files
def writejar(path,files):
    with zipfile.ZipFile(path,'w',compression=zipfile.ZIP_DEFLATED,compresslevel=6) as z:
        for name,content in sorted(files.items()):
            info=zipfile.ZipInfo(name,(2026,1,1,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED;info.external_attr=0o100644<<16
            z.writestr(info,content)
