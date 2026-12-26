package dev.feks.allfixmod.combined;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Gate so the combined copycat block registers only when Copycats+ is installed.
 * This class must not reference any Copycats+ type directly.
 */
@EventBusSubscriber(modid = "allfixmod", bus = EventBusSubscriber.Bus.MOD)
public final class CombinedRegistryGate {

    private CombinedRegistryGate() {}

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        if (!ModList.get().isLoaded("copycats")) return;
        CombinedRegistry.registerBlocks(event);
    }

    @SubscribeEvent
    public static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (!ModList.get().isLoaded("copycats")) return;
        CombinedRegistry.addToCreativeTabs(event);
    }
}
