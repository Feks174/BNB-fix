package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Client model binding for the combined copycat block: wraps the baked block and
 * item models with the Copycats+ copycat model wrapper, like Create Registrate's
 * blockModel(...) does for Copycats' own blocks.
 * <p>
 * Subscribed through {@link CombinedClientGate} so this class is never loaded
 * when Copycats+ is absent. Block models are keyed by a plain ResourceLocation,
 * item models by a ModelResourceLocation record, so keys are matched by
 * namespace + path prefix instead of exact equality.
 */
public final class CombinedClient {

    private static final String BLOCK_PATH = "block/copycat_stairs_slab";
    private static final String ITEM_PATH = "item/copycat_stairs_slab";

    private CombinedClient() {}

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, BakedModel> models = event.getModels();
        List<ResourceLocation> toWrap = new ArrayList<>();
        for (ResourceLocation key : models.keySet()) {
            if (!key.getNamespace().equals("allfixmod")) continue;
            String path = key.getPath();
            if (path.equals(BLOCK_PATH)
                    || path.equals(ITEM_PATH)
                    || path.equals(ITEM_PATH + "#inventory")) {
                toWrap.add(key);
            }
        }
        for (ResourceLocation key : toWrap) {
            BakedModel original = models.get(key);
            if (original == null) continue;
            models.put(key, CopycatModelCore.createModel(original, new StairsSlabModelCore()));
        }
    }
}
