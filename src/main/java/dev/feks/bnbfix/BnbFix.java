package dev.feks.bnbfix;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(BnbFix.MODID)
public class BnbFix {
    public static final String MODID = "bnbfix";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BnbFix(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(dev.feks.bnbfix.SchematicCapture::onServerTick);
        LOGGER.info("[BNB-fix] loaded: schematic wheel settings preservation active");
    }
}
