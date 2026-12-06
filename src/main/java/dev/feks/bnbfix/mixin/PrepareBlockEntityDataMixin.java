package dev.feks.bnbfix.mixin;

import com.simibubi.create.foundation.utility.BlockHelper;
import dev.qwxon.bitsntracks.content.BntFlangedCogwheelBlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Create only stores the "safe NBT" whitelist of a BlockEntity in schematic data.
 * For Bits 'n' Tracks cogwheels we force the FULL NBT so every tuned wheel setting
 * (offsets, pivot, route side, belt tension, grousers, tuning levels, suspension)
 * survives the schematic save -> print round trip.
 */
@Mixin(value = BlockHelper.class, remap = false)
public class PrepareBlockEntityDataMixin {

    @Inject(method = "prepareBlockEntityData", at = @At("HEAD"), cancellable = true)
    private static void bnbfix$fullNbt(Level level, BlockState blockState, BlockEntity blockEntity,
                                       CallbackInfoReturnable<CompoundTag> cir) {
        if (blockEntity instanceof BntFlangedCogwheelBlockEntity && level != null) {
            cir.setReturnValue(blockEntity.saveWithFullMetadata((HolderLookup.Provider) level.registryAccess()));
        }
    }
}
