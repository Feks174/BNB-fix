package dev.feks.bntfix;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Compatibility bridge to Sable (physical sub-levels / plots).
 * Uses reflection so we do not need Sable's companion classes at compile time;
 * everything is guarded, so the mod works fine without Sable installed.
 */
public final class SableCompat {
    private SableCompat() {
    }

    private static volatile boolean sablePresent = false;
    private static volatile boolean initTried = false;
    private static volatile Object sableHelper;
    private static volatile MethodHandle getContaining;

    private static synchronized void init() {
        if (initTried) {
            return;
        }
        initTried = true;
        try {
            if (!ModList.get().isLoaded("sable")) {
                return;
            }
            Class<?> sable = Class.forName("dev.ryanhcode.sable.Sable");
            Field helperField = sable.getField("HELPER");
            Object helper = helperField.get(null);
            if (helper == null) {
                return;
            }
            Method m = helper.getClass().getMethod("getContaining", Level.class, Vec3i.class);
            sableHelper = helper;
            // MethodHandle is several times cheaper per call than Method.invoke;
            // isInSubLevelPlot is called for every block of every explosion.
            getContaining = MethodHandles.lookup().unreflect(m);
            sablePresent = true;
        } catch (Throwable t) {
            sablePresent = false;
        }
    }

    /**
     * True when the given world position lies inside a Sable plot region
     * (physical contraption / sub-level block storage lives in far-away
     * chunks of the same ServerLevel).
     */
    public static boolean isInSubLevelPlot(ServerLevel level, BlockPos pos) {
        if (!initTried) {
            init();
        }
        MethodHandle handle = getContaining;
        Object helper = sableHelper;
        if (!sablePresent || handle == null || helper == null) {
            return false;
        }
        try {
            return handle.invoke(helper, level, pos) != null;
        } catch (Throwable t) {
            return false;
        }
    }
}
