"""Render and master original companion dialogue. Run using the local tools venv."""
import hashlib
import json
import os
from pathlib import Path

import numpy as np
import onnxruntime as ort
import pyloudnorm as pyln
import soundfile as sf
from kokoro_onnx import Kokoro

ROOT = Path(__file__).resolve().parent
MODEL = ROOT/'models/kokoro-v1.0.onnx'
VOICES = ROOT/'models/voices-v1.0.bin'
OUT = ROOT/'ogg'
OUT.mkdir(exist_ok=True)
options = ort.SessionOptions()
options.intra_op_num_threads = 2
options.inter_op_num_threads = 1
options.log_severity_level = 3
session = ort.InferenceSession(str(MODEL), options, providers=['CPUExecutionProvider'])
synth = Kokoro.from_session(session, str(VOICES))
voice = .80*synth.get_voice_style('am_puck') + .20*synth.get_voice_style('am_fenrir')
catalog = json.loads((ROOT/'dialogue.json').read_text())
meter = pyln.Meter(24000)
revision = 'kokoro-v1-blend80-puck20-fenrir-v1'
cache = ROOT/'render-cache.json'
signatures = json.loads(cache.read_text()) if cache.exists() else {}
for row in catalog:
    ident, text = row['id'], row['text']
    path = OUT/f'{ident}.ogg'
    digest = hashlib.sha256((revision+' '+text).encode()).hexdigest()
    if path.is_file() and signatures.get(ident)==digest:
        continue
    speed = 1.04 if ident.endswith('_1') else 1.08
    audio, rate = synth.create(text, voice, speed=speed, trim=False)
    assert rate == 24000
    # Leave consonants and short breaths intact around the voiced region.
    hits = np.flatnonzero(np.abs(audio) > 0.004)
    if not len(hits):
        raise ValueError(f'Silent render: {ident}')
    audio = audio[max(0, hits[0]-int(rate*.055)):min(len(audio),hits[-1]+int(rate*.105))]
    audio[:120] *= np.linspace(0,1,120)
    audio[-240:] *= np.linspace(1,0,240)
    current_loudness = meter.integrated_loudness(audio)
    gain = min(10**((-19-current_loudness)/20), .87/np.max(np.abs(audio)))
    audio = np.asarray(audio*gain, dtype=np.float32)
    tmp = path.with_suffix('.part')
    sf.write(tmp, audio, rate, format='OGG', subtype='VORBIS', compression_level=.55)
    actual, decoded_rate = sf.read(tmp)
    if decoded_rate != rate or actual.ndim != 1 or len(actual) != len(audio) or not np.isfinite(actual).all():
        raise ValueError(f'Bad encoded file: {tmp}')
    peak = float(np.max(np.abs(actual)))
    loudness = meter.integrated_loudness(actual)
    if peak >= 1 or not (-26 < loudness < -15) or not (0.65 < len(actual)/rate < 9):
        raise ValueError(f'Bad audio level or length: {ident} {peak:.3f} {loudness} {len(actual)/rate:.3f}')
    os.replace(tmp, path)
    signatures[ident] = digest
    cache.write_text(json.dumps(signatures, sort_keys=True, indent=2)+'\n')
    print(ident, f'{len(actual)/rate:.2f}s {loudness:.1f} LUFS', flush=True)
