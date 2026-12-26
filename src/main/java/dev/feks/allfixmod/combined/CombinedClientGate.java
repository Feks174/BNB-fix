package dev.feks.allfixmod.combined;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

/**
 * Client-side gate so CombinedClient (which references Copycats+ classes) is only
 * loaded when Copycats+ is installed.
 */
@EventBusSubscriber(modid = "allfixmod", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class CombinedClientGate {

    private CombinedClientGate() {}

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        if (!ModList.get().isLoaded("copycats")) return;
        CombinedClient.onModifyBakingResult(event);
    }
}
