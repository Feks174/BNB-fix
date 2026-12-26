package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Client model binding for the combined and fillable copycat blocks: wraps the
 * baked block and item models with the Copycats+ copycat model wrapper, like
 * Create Registrate's blockModel(...) does for Copycats' own blocks.
 * <p>
 * Subscribed through {@link CombinedClientGate} so this class is never loaded
 * when Copycats+ is absent. Block models are keyed by a standalone
 * ModelResourceLocation (empty variant), item models by an "inventory" variant,
 * so keys are matched by namespace + path instead of exact equality.
 */
public final class CombinedClient {

    private record Wrapped(String path, Supplier<CopycatModelCore> core) {}

    private static final List<Wrapped> WRAPPED = List.of(
            new Wrapped("block/copycat_stairs_slab", StairsSlabModelCore::new),
            new Wrapped("item/copycat_stairs_slab", StairsSlabModelCore::new),
            new Wrapped("block/fillable_vertical_stairs", FillableVerticalStairsModelCore::new),
            new Wrapped("item/fillable_vertical_stairs", FillableVerticalStairsModelCore::new),
            new Wrapped("block/fillable_slope", FillableSlopeModelCore::new),
            new Wrapped("item/fillable_slope", FillableSlopeModelCore::new),
            new Wrapped("block/fillable_panel", FillablePanelModelCore::new),
            new Wrapped("item/fillable_panel", FillablePanelModelCore::new),
            new Wrapped("block/fillable_pillar", () -> new FillableColumnModelCore(4)),
            new Wrapped("item/fillable_pillar", () -> new FillableColumnModelCore(4)),
            new Wrapped("block/fillable_post", () -> new FillableColumnModelCore(6)),
            new Wrapped("item/fillable_post", () -> new FillableColumnModelCore(6)),
            new Wrapped("block/fillable_corner", FillableCornerModelCore::new),
            new Wrapped("item/fillable_corner", FillableCornerModelCore::new));

    private CombinedClient() {}

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        List<ModelResourceLocation> toWrap = new ArrayList<>();
        for (ModelResourceLocation key : models.keySet()) {
            if (!key.id().getNamespace().equals("allfixmod")) continue;
            String path = key.id().getPath();
            for (Wrapped w : WRAPPED) {
                if (path.equals(w.path())) {
                    toWrap.add(key);
                    break;
                }
            }
        }
        for (ModelResourceLocation key : toWrap) {
            BakedModel original = models.get(key);
            if (original == null) continue;
            String path = key.id().getPath();
            for (Wrapped w : WRAPPED) {
                if (path.equals(w.path())) {
                    models.put(key, CopycatModelCore.createModel(original, w.core().get()));
                    break;
                }
            }
        }
    }
}
