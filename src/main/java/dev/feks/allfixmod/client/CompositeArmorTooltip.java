package dev.feks.allfixmod.client;

import dev.feks.allfixmod.PhysicalShellArmor;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Tooltip for composite armor blocks and every block whose characteristics
 * are equated to composite (s_a_b copmosite/composite armor, CBC nethersteel,
 * netherite block): a cannon HE shell cannot blast through it, so the tooltip
 * says exactly that.
 */
@EventBusSubscriber(modid = "allfixmod", value = Dist.CLIENT)
public final class CompositeArmorTooltip {

    private CompositeArmorTooltip() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        if (PhysicalShellArmor.tier(blockItem.getBlock().defaultBlockState()) != PhysicalShellArmor.TIER_COMPOSITE) {
            return;
        }
        event.getToolTip().add(Component.translatable("message.allfixmod.composite_armor")
                .withStyle(ChatFormatting.GRAY));
    }
}
