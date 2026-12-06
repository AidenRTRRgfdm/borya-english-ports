#!/usr/bin/env python3
"""Reconstruct the tested Fabric mod locally from the original English release."""
import argparse
import bz2
from hashlib import sha256
from io import BytesIO
import json
import os
import shutil
import subprocess
from pathlib import Path
from tempfile import NamedTemporaryFile
from urllib.request import Request, urlopen
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parent
ORIGINAL_URL = 'https://github.com/snixxyy/borya-english/releases/download/v1.0/borya_beta_by_snixxyy.zip'
ZIP_HASH = '07ab6ec5990950c728b4c32d8465e3a41c6bc3ee8a750d50bffb2dfb316c1268'
JAR_HASH = 'be53ce643a1cde87b81640e18413bf88a3a82a8fb775b652efd0d79af9365369'


def original(path):
    if path:
        data = path.read_bytes()
    else:
        print('Downloading the original English release from snixxyy on GitHub.')
        if shutil.which('curl'):
            data = subprocess.check_output(['curl','--fail','--silent','--show-error','--location','--retry','2','--proto','=https',ORIGINAL_URL],timeout=120)
        else:
            with urlopen(Request(ORIGINAL_URL, headers={'User-Agent':'borya-english-port-installer'}), timeout=90) as response:
                data = response.read()
    if sha256(data).hexdigest() == ZIP_HASH:
        with ZipFile(BytesIO(data)) as z:
            data = z.read('mods/mcfriend-1.0.0.jar')
    if sha256(data).hexdigest() != JAR_HASH:
        raise ValueError('The base file must be the unchanged English v1.0 release ZIP or its mcfriend-1.0.0.jar.')
    return data


def offset(data):
    if len(data) != 8:
        raise ValueError('Truncated BSDIFF integer.')
    n = int.from_bytes(data,'little')
    return -(n & ((1 << 63) - 1)) if n >> 63 else n


def apply(base, patch, expected_size):
    if patch[:8] != b'BSDIFF40' or offset(patch[24:32]) != expected_size:
        raise ValueError('Wrong patch header.')
    ctrl_size, diff_size = offset(patch[8:16]), offset(patch[16:24])
    ctrl_end, diff_end = 32 + ctrl_size, 32 + ctrl_size + diff_size
    if not (32 <= ctrl_end <= diff_end <= len(patch)):
        raise ValueError('Invalid BSDIFF stream lengths.')
    controls, diffs, extra = (BytesIO(bz2.decompress(s)) for s in (
        patch[32:ctrl_end], patch[ctrl_end:diff_end], patch[diff_end:]))
    output = bytearray()
    old = 0
    while len(output) < expected_size:
        count, literals, seek = (offset(controls.read(8)) for _ in range(3))
        if min(count,literals) < 0 or len(output) + count + literals > expected_size:
            raise ValueError('Invalid BSDIFF command.')
        block = bytearray(diffs.read(count))
        raw = extra.read(literals)
        if len(block) != count or len(raw) != literals:
            raise ValueError('Truncated BSDIFF data.')
        first, last = max(0,-old), min(count,len(base)-old)
        if last > first:
            block[first:last] = bytes((a+b) & 255 for a,b in zip(block[first:last],base[old+first:old+last]))
        output.extend(block)
        output.extend(raw)
        old += count + seek
    return output


def main():
    releases = ROOT/'releases'
    versions = json.loads((releases/'versions.json').read_text(encoding='utf-8'))
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('version', choices=[*versions,'all'])
    parser.add_argument('--base', type=Path, help='use a previously downloaded English v1.0 ZIP or JAR')
    parser.add_argument('--out', type=Path, default=ROOT/'dist', help='folder for the generated JARs')
    args = parser.parse_args()
    args.out.mkdir(parents=True,exist_ok=True)
    base = original(args.base)
    for version in (versions if args.version == 'all' else [args.version]):
        record = versions[version]
        target = args.out/record['filename']
        if target.exists() and sha256(target.read_bytes()).hexdigest() == record['sha256']:
            print('Already verified',target)
            continue
        patch = (releases/'patches'/(version+'.bsdiff')).read_bytes()
        if sha256(patch).hexdigest() != record['patch_sha256']:
            raise ValueError('The downloaded patch is incomplete or corrupt.')
        data = apply(base,patch,record['size'])
        if sha256(data).hexdigest() != record['sha256']:
            raise ValueError('Reconstructed mod does not match the tested build.')
        with NamedTemporaryFile(dir=args.out,delete=False) as out:
            temp = Path(out.name)
            out.write(data)
        try:
            os.replace(temp,target)
        finally:
            temp.unlink(missing_ok=True)
        print('Verified',target)


if __name__ == '__main__':
    main()
