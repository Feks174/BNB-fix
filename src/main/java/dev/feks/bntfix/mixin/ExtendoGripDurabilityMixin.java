package dev.feks.bntfix.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.equipment.extendoGrip.ExtendoGripItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Create 6.0.10 bug: rendering the Extendo Grip durability bar on the hotbar
 * reads the server config (AllConfigs.server().equipment...). While the world
 * is shutting down the config is already unloaded and the read throws
 * "Cannot get config value before config is loaded", crashing the client.
 * Guard all three bar renderers against that.
 */
@Mixin(value = ExtendoGripItem.class, remap = false)
public class ExtendoGripDurabilityMixin {

    @WrapMethod(method = "isBarVisible")
    private boolean bntfix$safeBarVisible(ItemStack stack, Operation<Boolean> original) {
        try {
            return original.call(stack);
        } catch (IllegalStateException e) {
            return false;
        }
    }

    @WrapMethod(method = "getBarWidth")
    private int bntfix$safeBarWidth(ItemStack stack, Operation<Integer> original) {
        try {
            return original.call(stack);
        } catch (IllegalStateException e) {
            return 0;
        }
    }

    @WrapMethod(method = "getBarColor")
    private int bntfix$safeBarColor(ItemStack stack, Operation<Integer> original) {
        try {
            return original.call(stack);
        } catch (IllegalStateException e) {
            return 0xFF5555;
        }
    }
}
