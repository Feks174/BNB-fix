package dev.feks.bntfix.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Filters blocked Tracks+ recipes out of the recipe list synced FROM A SERVER to the client.
 * The RecipeManager.apply mixin only removes recipes when they are loaded from JSON,
 * which does not happen on a client joining a foreign server: there the recipe set arrives
 * via the update-recipes packet and is installed by RecipeManager.replaceRecipes.
 * This makes the blocked Tracks+ items invisible in JEI / the recipe book even on servers
 * without bntfix (visual only - the server itself still has the recipes).
 */
@Mixin(ClientPacketListener.class)
public class SyncedRecipesFilterMixin {

    @Unique
    private static final Set<String> bntfix$blockedRecipePaths = Set.of(
            "suspension_track",
            "small_suspension_track",
            "large_suspension_track",
            "track_drive_wheel",
            "small_track_drive_wheel",
            "large_track_drive_wheel",
            "track_mount"
    );

    @Redirect(method = "handleUpdateRecipes",
            at = @At(value = "INVOKE",
                     target = "Lnet/minecraft/world/item/crafting/RecipeManager;replaceRecipes(Ljava/lang/Iterable;)V"),
            require = 0)
    private void bntfix$filterSyncedRecipes(RecipeManager manager, Iterable<RecipeHolder<?>> recipes) {
        List<RecipeHolder<?>> filtered = new ArrayList<>();
        for (RecipeHolder<?> holder : recipes) {
            ResourceLocation id = holder.id();
            if ("tracks".equals(id.getNamespace()) && bntfix$blockedRecipePaths.contains(id.getPath())) {
                continue;
            }
            filtered.add(holder);
        }
        manager.replaceRecipes(filtered);
    }
}
