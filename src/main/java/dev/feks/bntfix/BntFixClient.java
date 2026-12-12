package dev.feks.bntfix;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;

/**
 * Client-side entry point of bntfix.
 * Registers the flat red-square model as an additional baked model so it is always
 * available, no matter which resource pack wins for the Tracks+ model files.
 */
@Mod(value = BntFix.MODID, dist = Dist.CLIENT)
public class BntFixClient {

    public static final ModelResourceLocation RED_SQUARE_MODEL = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(BntFix.MODID, "item/red_square"));

    public BntFixClient(IEventBus modEventBus) {
        modEventBus.addListener(this::onRegisterAdditional);
    }

    private void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        event.register(RED_SQUARE_MODEL);
        BntFix.LOGGER.info("[BnT-fix] red-square model registered: {}", RED_SQUARE_MODEL);
    }

    public static BakedModel redSquareModel() {
        return Minecraft.getInstance().getModelManager().getModel(RED_SQUARE_MODEL);
    }
}
