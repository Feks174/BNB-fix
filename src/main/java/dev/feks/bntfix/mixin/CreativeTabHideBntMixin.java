package dev.feks.bntfix.mixin;
// (see also TracksRecipesRemoveMixin - recipes are removed programmatically,
// because data-pack overrides lose the load-order race against the tracks mod)

import dev.feks.bntfix.BntItemFilter;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.Set;

/**
 * Hides the blocked Tracks+ items (track mounts, suspension tracks,
 * track drive wheels) from every creative tab and the search tab,
 * leaving only the Suspension Key visible. Bits 'n' Tracks is untouched.
 */
@Mixin(CreativeModeTab.class)
public class CreativeTabHideBntMixin {

    @Shadow
    private Collection<ItemStack> displayItems;

    @Shadow
    private Set<ItemStack> displayItemsSearchTab;

    @Inject(method = "buildContents(Lnet/minecraft/world/item/CreativeModeTab$ItemDisplayParameters;)V",
            at = @At("RETURN"))
    private void bntfix$hideBlockedItems(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci) {
        if (displayItems != null) {
            displayItems.removeIf(BntItemFilter::isBlocked);
        }
        if (displayItemsSearchTab != null) {
            displayItemsSearchTab.removeIf(BntItemFilter::isBlocked);
        }
    }
}
