"""Apply the English release's string-concatenation recipes to compiled Java constants."""
import struct
from pathlib import PurePosixPath


def apply_recipes(classes, translations):
    result = {}
    for name, bytecode in classes.items():
        cls = name[:-6].split('$')[0].replace('/fabric/client/', '/client/')
        table = translations.get(cls, {})
        recipes = {k.encode('utf-8'):v.encode('utf-8') for k,v in table.items() if '\x01' in k or '\x02' in k}
        result[name] = replace_strings(bytecode, recipes) if recipes else bytecode
    return result


def replace_strings(bytecode, recipes):
    # CONSTANT_String may share its UTF8 with a Java field name. Point only
    # string constants at new text and leave all other constant uses intact.
    count = int.from_bytes(bytecode[8:10], 'big')
    pos = 10
    index = 1
    refs, utf8 = {}, {}
    while index < count:
        tag = bytecode[pos]
        pos += 1
        if tag == 1:
            length = int.from_bytes(bytecode[pos:pos+2], 'big')
            utf8[index] = bytecode[pos+2:pos+2+length]
            pos += 2 + length
        else:
            width = {3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[tag]
            if tag == 8:
                refs[pos] = int.from_bytes(bytecode[pos:pos+2], 'big')
            if tag in (5,6):
                index += 1
            pos += width
        index += 1
    pool = bytearray(bytecode[:pos]); extra = bytearray()
    for offset, index in refs.items():
        if utf8[index] in recipes:
            translated = recipes[utf8[index]]
            pool[offset:offset+2] = struct.pack('>H',count)
            extra.extend(b'\x01'+struct.pack('>H',len(translated))+translated)
            count += 1
    if not extra:
        return bytecode
    pool[8:10] = struct.pack('>H',count)
    return bytes(pool + extra) + bytecode[pos:]
