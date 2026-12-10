package dev.feks.bntfix;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.ModList;

/**
 * Compatibility bridge to Sable (physical sub-levels / plots).
 * All calls are guarded so the mod works fine without Sable installed.
 */
public final class SableCompat {
    private SableCompat() {
    }

    public static boolean sableLoaded() {
        return ModList.get().isLoaded("sable");
    }

    /**
     * True when the given world position lies inside a Sable plot region
     * (physical contraption / sub-level block storage lives in far-away
     * chunks of the same ServerLevel).
     */
    public static boolean isInSubLevelPlot(ServerLevel level, BlockPos pos) {
        if (!sableLoaded()) {
            return false;
        }
        try {
            return dev.ryanhcode.sable.Sable.HELPER.getContaining(level, pos) != null;
        } catch (Throwable t) {
            return false;
        }
    }
}
