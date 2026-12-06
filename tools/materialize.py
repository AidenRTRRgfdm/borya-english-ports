"""Apply the per-target API adapters using the actual installed game's classes."""
import importlib
from pathlib import Path
import re
import sys
import zipfile
from inputs import ROOT

def materialize(version, base, target, game):
    with zipfile.ZipFile(game) as z:
        classes={n[:-6].replace('/','.') for n in z.namelist() if n.endswith('.class')}
    simple={}
    for name in classes:
        if name.startswith(('net.minecraft.','com.mojang.')) and '$' not in name:
            simple.setdefault(name.rsplit('.',1)[-1],[]).append(name)
    classes.update(name.replace('$','.') for name in list(classes) if '$' in name)
    def fix(match):
        old=match.group(1)
        options=simple.get(old.rsplit('.',1)[-1],[])
        return 'import '+(options[0] if old not in classes and len(options)==1 else old)+';'
    sys.path.insert(0,str(ROOT/'adapters'))
    adapters=[importlib.import_module(name) for name in ('server_variants','client_variants','debug_variants','integration_variants')]
    paths=[]
    for file in sorted(base.rglob('*.java')):
        rel=file.relative_to(base)
        value=file.read_text(encoding='utf-8')
        if 'net.minecraft.resources.Identifier' in classes:
            value=re.sub(r'\bResourceLocation\b','Identifier',value)
        value=re.sub(r'(?m)^import ((?:net\.minecraft|com\.mojang)\.[\w.]+);',fix,value)
        for module in adapters:
            value=module.transform(rel.as_posix(),value,version)
        dest=target/rel
        dest.parent.mkdir(parents=True,exist_ok=True)
        dest.write_text(value,encoding='utf-8',newline='\n')
        paths.append(dest)
    return paths
