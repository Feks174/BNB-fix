#!/usr/bin/env python3
"""
Assembles ONE jar containing all three mods:

  1. Bits 'n' Tracks Community Edition 3.1.0 (already patched:
     type="incompatible" blocks stripped by patch_bnt_ce.py)  - GPL-3.0-only
  2. Create: Tracks+ 1.0.6b7 (already patched: the redundant BnT 1.0.3.1
     wheel-mount block mixin is removed from tracks.mixins.json by
     patch_tracks_plus.py; WheelMountOffsetMixin stays and its class is
     overridden by bntfix's patched copy below)               - MIT
  3. BnT-fix (built by Gradle)                                 - MIT
     class files from this jar OVERRIDE same-named class files from
     CE/Tracks+ (used to ship the patched Tracks+ wheel-mount mixin)

A single FML jar may declare several [[mods]] blocks, so the merged jar gets
one combined META-INF/neoforge.mods.toml with all three mods, all three mixin
configs and all dependency blocks (the incompatible ones are already gone in
the patched inputs).

Conflict handling:
  - META-INF/MANIFEST.MF, META-INF/neoforge.mods.toml, pack.mcmeta: taken
    from the first jar that provides them (CE, then Tracks+, then bntfix);
  - icon.png: CE keeps the name; Tracks+ logo is renamed to tracks_icon.png
    and its logoFile in the merged toml is updated accordingly;
  - overlapping data JSON tag files (e.g. minecraft mineable tags): the
    "values" arrays are merged (union, order-preserving).

Usage: python3 build_unified.py <bnt-ce-patched.jar> <tracks-plus-patched.jar> \
           <bntfix.jar> <output.jar>
"""
import json
import re
import sys
import zipfile

TP_LOGO_RENAME = ("icon.png", "tracks_icon.png")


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


def merge_toml(ce_text, tp_text, fix_text):
    ce_header, ce_blocks = split_toml(ce_text)
    tp_header, tp_blocks = split_toml(tp_text)
    fix_header, fix_blocks = split_toml(fix_text)

    mods, mixins, deps = [], [], []
    seen_mixins = set()
    for text, blocks in ((ce_text, ce_blocks), (tp_text, tp_blocks), (fix_text, fix_blocks)):
        for block in blocks:
            kind = block_kind(block)
            if kind == 'mods':
                b = list(block)
                if text is tp_text:
                    b = [line.replace('"%s"' % TP_LOGO_RENAME[0], '"%s"' % TP_LOGO_RENAME[1])
                         for line in b]
                mods.append('\n'.join(b).rstrip())
            elif kind == 'mixins':
                cfg = mixin_config(block)
                if cfg and cfg not in seen_mixins:
                    seen_mixins.add(cfg)
                    mixins.append(cfg)
            elif kind == 'deps':
                deps.append('\n'.join(block).rstrip())

    license_names = []
    for t in (ce_text, tp_text, fix_text):
        for line in t.splitlines():
            if line.lstrip().startswith('license'):
                v = re.search(r'=\s*"?([^"\n]+)"?', line)
                if v:
                    license_names.append(v.group(1).strip())
                break

    out = ['modLoader="javafml"', 'loaderVersion="[1,)"',
           'license="%s"' % ' / '.join(dict.fromkeys(license_names))]
    out += ['', '# Unified jar built by bntfix CI (build_unified.py).',
            '# Contains Bits \'n\' Tracks CE, Create: Tracks+ and BnT-fix as separate mods.', '']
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
    if len(sys.argv) != 5:
        print(__doc__)
        sys.exit(1)
    ce_path, tp_path, fix_path, dst = sys.argv[1:5]
    sources = [('CE', ce_path), ('Tracks+', tp_path), ('bntfix', fix_path)]

    entries = {}        # entry name -> bytes (ordered dict)
    toml_texts = {}
    for label, path in sources:
        with zipfile.ZipFile(path, 'r') as zin:
            for item in zin.infolist():
                name = item.filename
                if item.is_dir():
                    continue
                if name == 'META-INF/neoforge.mods.toml':
                    toml_texts[label] = zin.read(name).decode('utf-8')
                    continue
                if name in ('META-INF/MANIFEST.MF', 'pack.mcmeta', 'LICENSE', 'THIRD_PARTY_NOTICES.md'):
                    if name not in entries:
                        entries[name] = zin.read(name)
                    continue
                original_name = item.filename
                if name == TP_LOGO_RENAME[0] and label == 'Tracks+':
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
    entries['META-INF/neoforge.mods.toml'] = merge_toml(
        toml_texts['CE'], toml_texts['Tracks+'], toml_texts['bntfix']).encode('utf-8')

    with zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED) as zout:
        for name, data in entries.items():
            zout.writestr(name, data)
    print('Unified jar written to', dst)


if __name__ == '__main__':
    main()
