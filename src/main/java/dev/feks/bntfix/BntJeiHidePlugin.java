package dev.feks.bntfix;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Optional JEI integration: hides the blocked Bits 'n' Tracks items
 * (cogwheels, industrial belt, technical hidden cogwheels) from JEI,
 * leaving only the Cog Alignment Lever (suspension key) visible.
 * Loads only when JEI is installed.
 */
@JeiPlugin
public class BntJeiHidePlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(BntFix.MODID, "bntfix_item_hider");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        List<ItemStack> hidden = BntItemFilter.blockedStacks();
        if (hidden.isEmpty()) {
            return;
        }
        jeiRuntime.getIngredientVisibility().hideIngredients(
                VanillaTypes.ITEM_STACK, hidden, List.of(UidContext.Ingredient, UidContext.Recipe));
    }
}
