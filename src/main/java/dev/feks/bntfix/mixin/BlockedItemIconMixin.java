package dev.feks.bntfix.mixin;

import dev.feks.bntfix.BlockedTracks;
import dev.feks.bntfix.BntFixClient;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/**
 * Forces the flat red-square model for every blocked Tracks+ item at render time.
 * Runs AFTER resource-pack model resolution and after any post-bake model changes
 * other mods make, so the icon is red everywhere: creative tab, JEI, held item,
 * dropped item, item frames.
 */
@Mixin(ItemRenderer.class)
public class BlockedItemIconMixin {

    @ModifyReturnValue(
            method = "getModel(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)Lnet/minecraft/client/resources/model/BakedModel;",
            at = @At("RETURN"),
            require = 0)
    private BakedModel bntfix$redSquareForBlockedItems(BakedModel original, ItemStack stack, Level level,
                                                       LivingEntity entity, int seed) {
        if (original != null && !stack.isEmpty() && BlockedTracks.isBlockedItem(stack.getItem())) {
            return BntFixClient.redSquareModel();
        }
        return original;
    }
}
