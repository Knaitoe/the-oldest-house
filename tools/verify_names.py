#!/usr/bin/env python3
"""0.4.826: whatever the game looks up by a key of the mod's own has words to show for it.

The game shows the key itself where the language file has no line for it. This fails if a setting, a page of them or the file they are
kept in has none; if a way to die has not both its lines, the second being the one the game uses when somebody else had just struck the
one who died; if a sound with a subtitle has no line for it; or if a source file asks for a line that is not there.
"""
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent / 'src' / 'main'
MOD = 'the_oldest_house'
WORDS = json.loads((ROOT / f'resources/assets/{MOD}/lang/en_us.json').read_text(encoding='utf-8'))
SOURCES = {p: p.read_text(encoding='utf-8') for p in sorted((ROOT / 'java').rglob('*.java'))}
wanted = {}


def want(key, why):
    if key not in WORDS:
        wanted.setdefault(key, why)


settings = files = 0
for path, text in SOURCES.items():
    if 'ModConfigSpec.Builder' in text:
        for key in re.findall(r'\.(?:push|define|defineInRange|defineEnum|defineList|defineListAllowEmpty|defineInList)\(\s*"([A-Za-z0-9_]+)"', text):
            settings += 1
            want(f'{MOD}.configuration.{key}', f'a setting in {path.name}')
    for kind, name in re.findall(r'registerConfig\(ModConfig\.Type\.(\w+),\s*[\w.]+\.SPEC(?:,\s*MOD_ID \+ "([^"]+)")?\)', text):
        files += 1
        file = MOD + (name or f'-{kind.lower()}.toml')
        section = re.sub(r'[^a-zA-Z0-9]+', '.', file).strip('.').lower()
        for suffix in ('', '.title'):
            want(f'{MOD}.configuration.section.{section}{suffix}', f'the settings kept in {file}')
    for key in re.findall(r'translatable\(\s*"([a-z_.A-Z0-9]+)"\s*[,)]', text):
        if MOD in key:
            want(key, f'asked for in {path.name}')
deaths = sorted((ROOT / f'resources/data/{MOD}/damage_type').glob('*.json'))
for path in deaths:
    way = json.loads(path.read_text(encoding='utf-8'))['message_id']
    want(f'death.attack.{way}', f'a death by {path.stem}')
    # One that is always somebody's blow names them, bare-handed or not, and never uses the second line.
    if f'death.attack.{way}.item' not in WORDS:
        want(f'death.attack.{way}.player', f'a death by {path.stem}, somebody else having struck them just before')
sounds = json.loads((ROOT / f'resources/assets/{MOD}/sounds.json').read_text(encoding='utf-8'))
for name, sound in sounds.items():
    if 'subtitle' in sound:
        want(sound['subtitle'], f'the subtitle of {name}')
if settings < 40 or files < 3 or len(deaths) < 6:
    print(f'the check has lost sight of the settings or the deaths: {settings}, {files}, {len(deaths)}')
    sys.exit(1)
if wanted:
    print('\n'.join(f'{key}: no line for it ({why})' for key, why in wanted.items()))
    sys.exit(1)
print(f'names: {settings} settings in {files} files, {len(deaths)} ways to die and {len(sounds)} sounds have their words')
