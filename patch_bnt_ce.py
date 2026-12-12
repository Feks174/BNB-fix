#!/usr/bin/env python3
"""
Patches Bits 'n' Tracks Community Edition 3.1.0 so it can run alongside
Create: Tracks+ (mod id "tracks").

BnT CE 3.1.0 declares a hard `type="incompatible"` dependency on "tracks"
(and on "suspension_wrench") in META-INF/neoforge.mods.toml, which makes FML
refuse to launch the game with Tracks+ installed. This script removes those
incompatible-dependency blocks from the manifest.

The mod is GPL-3.0-only, so redistributing the modified binary is permitted
(source: https://github.com/Atmerek/bits-n-tracks-ce). The only change is the
removal of the two `type="incompatible"` blocks; no code is touched.

Usage: python3 patch_bnt_ce.py <input.jar> <output.jar>
"""
import sys
import zipfile


def strip_incompatible_blocks(toml_text):
    lines = toml_text.splitlines(keepends=True)
    out = []
    removed = []
    i = 0
    while i < len(lines):
        if lines[i].strip() == '[[dependencies.bits_n_tracks]]':
            j = i + 1
            while j < len(lines) and not lines[j].startswith('[['):
                j += 1
            block = lines[i:j]
            if any(l.strip() == 'type="incompatible"' for l in block):
                modid = next((l.strip() for l in block if l.strip().startswith('modId=')), '?')
                removed.append(modid)
            else:
                out.extend(block)
            i = j
        else:
            out.append(lines[i])
            i += 1
    return ''.join(out), removed


def main():
    if len(sys.argv) != 3:
        print(__doc__)
        sys.exit(1)
    src, dst = sys.argv[1], sys.argv[2]
    manifest_path = 'META-INF/neoforge.mods.toml'

    with zipfile.ZipFile(src, 'r') as zin:
        toml = zin.read(manifest_path).decode('utf-8')
        patched, removed = strip_incompatible_blocks(toml)
        if not removed:
            print('No incompatible-dependency blocks found; jar copied as-is')
        else:
            print('Removed incompatible dependency blocks for:', ', '.join(removed))
        with zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED) as zout:
            for item in zin.infolist():
                if item.filename == manifest_path:
                    zout.writestr(item, patched)
                else:
                    zout.writestr(item, zin.read(item.filename))
    print('Patched jar written to', dst)


if __name__ == '__main__':
    main()
