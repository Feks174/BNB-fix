#!/usr/bin/env python3
"""
Patches Create: Tracks+ 1.0.6b7 so it can run alongside
Bits 'n' Tracks Community Edition 3.1.0.

Tracks+ ships two mixins that target the wheel-mount classes of the ORIGINAL
Bits 'n' Tracks 1.0.3.1 / Create: Offroad suspension tuning:

  - WheelMountOffsetMixin   (@ModifyConstant on sable$physicsTick spring/grip
                             constants) - CE 3.1.0 rewrote the wheel-mount
                             physics and already applies its own compat mixin
                             (bits_n_tracks.mixins.json:compat.WheelMountBlockEntityMixin)
                             to the same constants. The leftover Tracks+
                             @ModifyConstant finds 0 targets and, because
                             tracks.mixins.json has "defaultRequire": 1 and
                             "required": true, that throws
                             InjectionError: Critical injection failure while
                             the Offroad mod loads -> game crash at startup.
  - WheelMountBlockMixin    (injects into Offroad WheelMountBlock init/state)
                             - redundant with CE's own wheel-mount integration.

This script removes those two entries from tracks.mixins.json. The client
KineticBlockEntityRendererMixin is kept: its target (Create's
KineticBlockEntityRenderer#renderRotatingBuffer) still exists in Create 6.0.10
and it uses require=0, so it is safe.

Tracks+ is MIT-licensed (META-INF/neoforge.mods.toml), so redistributing the
modified jar is permitted. No code is changed - only the mixin manifest.

Usage: python3 patch_tracks_plus.py <input.jar> <output.jar> [mixin names...]
       (default names: WheelMountOffsetMixin WheelMountBlockMixin)
"""
import json
import sys
import zipfile

DEFAULT_REMOVE = ["WheelMountOffsetMixin", "WheelMountBlockMixin"]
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
