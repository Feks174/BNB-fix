package dev.feks.bntfix;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(BntFix.MODID)
public class BntFix {
    public static final String MODID = "bntfix";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BntFix(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(dev.feks.bntfix.SchematicCapture::onServerTick);
        LOGGER.info("[BnT-fix] loaded: schematic wheel settings preservation active");
    }
}
