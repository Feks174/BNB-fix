#!/usr/bin/env python3
"""
Patches Create: Tracks+ 1.0.6b7 so it can run alongside
Bits 'n' Tracks Community Edition 3.1.0.

Tracks+ ships two mixins that target the wheel-mount classes of the ORIGINAL
Bits 'n' Tracks 1.0.3.1 / Create: Offroad suspension tuning:

  - WheelMountBlockMixin    (injects into Offroad WheelMountBlock init/state)
                             - redundant with CE's own wheel-mount integration,
                             removed here.

  - WheelMountOffsetMixin   is KEPT in tracks.mixins.json: the Tracks+ client
                             renderer (AdjustableWheelMountRenderer, registered
                             for Offroad's wheel-mount block entity) casts the
                             block entity to WheelMountOffsetAccess, which only
                             exists when this mixin applies. Removing it (as
                             earlier bntfix releases did) turns every Offroad
                             wheel-mount render into
                             ClassCastException: WheelMountBlockEntity cannot
                             be cast to WheelMountOffsetAccess -> game crash
                             when a wheel comes on screen (e.g. a flipped
                             tracked tank).
                             Its conflicting @ModifyConstant injections on
                             sable$physicsTick (spring 40.0 / drive 1.75 /
                             grip -0.6) are instead removed from the CLASS:
                             bntfix compiles a patched copy
                             (dev.qwxon.tracks.mixin.WheelMountOffsetMixin,
                             without the @ModifyConstant, @Pseudo by target
                             name) and build_unified.py lets the bntfix copy
                             override the original Tracks+ class in the
                             merged jar.

This script removes WheelMountBlockMixin from tracks.mixins.json. The client
KineticBlockEntityRendererMixin is kept: its target (Create's
KineticBlockEntityRenderer#renderRotatingBuffer) still exists in Create 6.0.10
and it uses require=0, so it is safe.

Tracks+ is MIT-licensed (META-INF/neoforge.mods.toml), so redistributing the
modified jar is permitted. No code is changed here - only the mixin manifest.

Usage: python3 patch_tracks_plus.py <input.jar> <output.jar> [mixin names...]
       (default name: WheelMountBlockMixin)
"""
import json
import sys
import zipfile

DEFAULT_REMOVE = ["WheelMountBlockMixin"]
MIXIN_CONFIG = "tracks.mixins.json"


def main():
    if len(sys.argv) < 3:
        print(__doc__)
        sys.exit(1)
    src, dst = sys.argv[1], sys.argv[2]
    remove = set(sys.argv[3:]) if len(sys.argv) > 3 else set(DEFAULT_REMOVE)

    with zipfile.ZipFile(src, 'r') as zin:
        config = json.loads(zin.read(MIXIN_CONFIG).decode('utf-8'))
        removed, kept = [], []
        for section in ('mixins', 'client', 'server'):
            entries = config.get(section)
            if not isinstance(entries, list):
                continue
            for name in entries:
                if name in remove:
                    removed.append(name)
                else:
                    kept.append(name)
            config[section] = kept
            kept = []
        if not removed:
            print('Nothing to remove - mixin config already patched?')
        else:
            print('Removed mixins from %s: %s' % (MIXIN_CONFIG, ', '.join(removed)))
        patched = json.dumps(config, indent=2) + '\n'

        with zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED) as zout:
            for item in zin.infolist():
                if item.filename == MIXIN_CONFIG:
                    zout.writestr(item, patched)
                else:
                    zout.writestr(item, zin.read(item.filename))
    print('Patched jar written to', dst)


if __name__ == '__main__':
    main()
