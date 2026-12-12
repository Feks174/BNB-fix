package dev.feks.bntfix;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(BntFix.MODID)
public class BntFix {
    public static final String MODID = "bntfix";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BntFix(IEventBus modEventBus, ModContainer modContainer) {
        logHeapHint();
        LOGGER.info("[BnT-fix] loaded");
    }

    /**
     * Low-RAM helper: at startup, log how big the JVM heap actually is and
     * whether it makes sense for this mod pack. Players on 8 GB machines often
     * either allocate far too much (16 GB -> lazy GC, huge heap numbers, long
     * pauses) or far too little (<4 GB -> OutOfMemoryError with ~150 mods).
     */
    private static void logHeapHint() {
        long maxMB = Runtime.getRuntime().maxMemory() >> 20;
        if (maxMB < 3584) {
            LOGGER.warn("[BnT-fix] Heap is only {} MB. This mod pack needs ~6-8 GB; expect OutOfMemoryError or heavy lag. If you cannot allocate more, disable shaders (Iris), lower Distant Horizons distance and view distance.", maxMB);
        } else if (maxMB > 12288) {
            LOGGER.info("[BnT-fix] Heap is {} MB - more than needed. 8 GB is enough for this pack; a larger heap just makes GC lazier and memory usage look bigger. Consider lowering to 8192 MB.", maxMB);
        } else {
            LOGGER.info("[BnT-fix] Heap: {} MB - good size for this mod pack.", maxMB);
        }
    }
}
