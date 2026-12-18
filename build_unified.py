#!/usr/bin/env python3
"""
Assembles ONE jar containing several NeoForge mods:

  1. Bits 'n' Tracks Community Edition 3.1.0 (already patched:
     type="incompatible" blocks stripped by patch_bnt_ce.py)  - GPL-3.0-only
  2. Create: Tracks+ 1.0.6b7 (already patched: the redundant BnT 1.0.3.1
     wheel-mount block mixin is removed from tracks.mixins.json by
     patch_tracks_plus.py; WheelMountOffsetMixin stays and its class is
     overridden by bntfix's patched copy below)               - MIT
  3. BnT-fix (built by Gradle)                                - MIT
     class files from this jar OVERRIDE same-named class files from
     CE/Tracks+ (used to ship the patched Tracks+ wheel-mount mixin)
  4..N. any further fix-mod jars (copycatscrashfix, cbccompactmountfix,
     trackstweaks, vestcrafts, cbccontraptiondamage, ...) built by their
     own repositories' CI and passed as additional arguments.

A single FML jar may declare several [[mods]] blocks, so the merged jar gets
one combined META-INF/neoforge.mods.toml with every mod, all mixin configs
and all dependency blocks (the incompatible ones are already gone in the
patched inputs).

Conflict handling:
  - META-INF/MANIFEST.MF, META-INF/neoforge.mods.toml, pack.mcmeta: taken
    from the first jar that provides them (CE, then Tracks+, then the rest);
  - icon.png: CE keeps the name; Tracks+ logo is renamed to tracks_icon.png
    and its logoFile in the merged toml is updated accordingly;
  - overlapping data JSON tag files (e.g. minecraft mineable tags): the
    "values" arrays are merged (union, order-preserving);
  - class files from a jar whose filename contains "bntfix" OVERRIDE
    same-named class files from any earlier jar;
  - identical [[dependencies.*]] blocks from different input jars are
    deduplicated.

Usage: python3 build_unified.py <jar1> <jar2> ... <jarN> <output.jar>
       (jar order matters: pass CE, Tracks+ first and bntfix last)
"""
import json
import os
import re
import sys
import zipfile

TP_LOGO_RENAME = ("icon.png", "tracks_icon.png")


def label_for(path):
    base = os.path.basename(path).lower()
    if 'tracks_plus' in base or 'tracks-plus' in base:
        return 'tracks_plus'
    if 'bntfix' in base:
        return 'bntfix'
    return base


def split_toml(text):
    """Split a neoforge.mods.toml into (header, blocks). A block starts at a
    line beginning with '[[' and runs until the next such line."""
    lines = text.splitlines()
    blocks = []
    header = []
    cur = None
    for line in lines:
        if line.lstrip().startswith('[['):
            if cur is not None:
                blocks.append(cur)
            cur = [line]
        elif cur is None:
            header.append(line)
        else:
            cur.append(line)
    if cur is not None:
        blocks.append(cur)
    return header, blocks


def block_kind(block):
    first = block[0].lstrip()
    if first.startswith('[[mods]]'):
        return 'mods'
    if first.startswith('[[mixins]]'):
        return 'mixins'
    if first.startswith('[[dependencies'):
        return 'deps'
    return 'other'


def mixin_config(block):
    for line in block:
        m = re.search(r'config\s*=\s*"([^"]+)"', line)
        if m:
            return m.group(1)
    return None


def merge_toml(labelled_texts):
    """labelled_texts: list of (label, toml_text)."""
    mods, mixins, deps = [], [], []
    seen_mixins = set()
    seen_deps = set()
    license_names = []
    for label, text in labelled_texts:
        header, blocks = split_toml(text)
        for line in text.splitlines():
            if line.lstrip().startswith('license'):
                v = re.search(r'=\s*"?([^"\n]+)"?', line)
                if v:
                    license_names.append(v.group(1).strip())
                break
        for block in blocks:
            kind = block_kind(block)
            if kind == 'mods':
                b = list(block)
                if label == 'tracks_plus':
                    b = [line.replace('"%s"' % TP_LOGO_RENAME[0], '"%s"' % TP_LOGO_RENAME[1])
                         for line in b]
                mods.append('\n'.join(b).rstrip())
            elif kind == 'mixins':
                cfg = mixin_config(block)
                if cfg and cfg not in seen_mixins:
                    seen_mixins.add(cfg)
                    mixins.append(cfg)
            elif kind == 'deps':
                b = '\n'.join(block).rstrip()
                if b not in seen_deps:
                    seen_deps.add(b)
                    deps.append(b)

    out = ['modLoader="javafml"', 'loaderVersion="[1,)"',
           'license="%s"' % ' / '.join(dict.fromkeys(license_names))]
    out += ['', '# Unified jar built by bntfix CI (build_unified.py).',
            '# Contains Bits \'n\' Tracks CE, Create: Tracks+, BnT-fix and the'
            ' Feks174 fix mods as separate mods.', '']
    out += [mods[0], ''] if mods else []
    for m in mods[1:]:
        out += [m, '']
    for cfg in mixins:
        out += ['[[mixins]]', '    config="%s"' % cfg, '']
    for d in deps:
        out += [d, '']
    return '\n'.join(out).rstrip() + '\n'


def merge_json_values(a, b):
    try:
        da, db = json.loads(a), json.loads(b)
        if isinstance(da.get('values'), list) and isinstance(db.get('values'), list):
            seen = list(da['values'])
            for v in db['values']:
                if v not in seen:
                    seen.append(v)
            da['values'] = seen
            return json.dumps(da, indent=2) + '\n'
    except Exception:
        pass
    return None


def main():
    if len(sys.argv) < 4:
        print(__doc__)
        sys.exit(1)
    paths = sys.argv[1:-1]
    dst = sys.argv[-1]

    entries = {}        # entry name -> bytes (ordered dict)
    labelled_texts = []  # (label, neoforge.mods.toml text)
    for path in paths:
        label = label_for(path)
        with zipfile.ZipFile(path, 'r') as zin:
            for item in zin.infolist():
                name = item.filename
                if item.is_dir():
                    continue
                if name == 'META-INF/neoforge.mods.toml':
                    labelled_texts.append((label, zin.read(name).decode('utf-8')))
                    continue
                if name in ('META-INF/MANIFEST.MF', 'pack.mcmeta', 'LICENSE', 'THIRD_PARTY_NOTICES.md'):
                    if name not in entries:
                        entries[name] = zin.read(name)
                    continue
                original_name = item.filename
                if name == TP_LOGO_RENAME[0] and label == 'tracks_plus':
                    name = TP_LOGO_RENAME[1]
                if name in entries:
                    if label == 'bntfix' and name.endswith('.class'):
                        entries[name] = zin.read(original_name)
                        print('override class from bntfix:', name)
                        continue
                    merged = merge_json_values(entries[name], zin.read(original_name))
                    if merged is not None:
                        entries[name] = merged.encode('utf-8')
                        print('merged json values:', name)
                    else:
                        print('skip duplicate %s from %s' % (name, label))
                    continue
                entries[name] = zin.read(original_name)

    entries['META-INF/neoforge.mods.toml'] = merge_toml(labelled_texts).encode('utf-8')

    with zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED) as zout:
        for name, data in entries.items():
            zout.writestr(name, data)
    print('Unified jar written to', dst, '(%d input jars)' % len(paths))


if __name__ == '__main__':
    main()
