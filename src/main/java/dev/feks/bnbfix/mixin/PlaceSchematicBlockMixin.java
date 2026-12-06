package dev.feks.bnbfix.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.foundation.utility.BlockHelper;
import dev.feks.bnbfix.BnbFix;
import dev.feks.bnbfix.SchematicCapture;
import dev.qwxon.bitsntracks.content.BntFlangedCogwheelBlock;
import dev.qwxon.bitsntracks.content.HiddenCogwheelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = BlockHelper.class, remap = false)
public class PlaceSchematicBlockMixin {

    @WrapMethod(method = "placeSchematicBlock")
    private static void bnbfix$capture(Level world, BlockState state, BlockPos target, ItemStack stack,
                                       CompoundTag data, Operation<Void> original) {
        if (!world.isClientSide()
            && (state.getBlock() instanceof BntFlangedCogwheelBlock
                || state.getBlock() instanceof HiddenCogwheelBlock)) {
            if (data != null) {
                SchematicCapture.capture(world, target, data);
            } else {
                BnbFix.LOGGER.warn("[BNB-fix] schematic block at {} placed WITHOUT saved settings (data=null)",
                    target.toShortString());
            }
        }
        original.call(world, state, target, stack, data);
    }
}
