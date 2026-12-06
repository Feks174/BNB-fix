package dev.feks.bntfix.mixin;

import com.simibubi.create.foundation.utility.BlockHelper;
import dev.qwxon.bitsntracks.content.BntFlangedCogwheelBlock;
import dev.qwxon.bitsntracks.content.HiddenCogwheelBlock;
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
 * Create only stores the "safe NBT" whitelist of a BlockEntity in schematic data
 * (and plain KineticBlockEntity gets NO data at all). For Bits 'n' Tracks cogwheels
 * - visible (BntFlangedCogwheelBlock) and hidden/physics (HiddenCogwheelBlock) -
 * we force the FULL NBT so every tuned wheel setting survives the schematic
 * save -> print round trip.
 */
@Mixin(value = BlockHelper.class, remap = false)
public class PrepareBlockEntityDataMixin {

    @Inject(method = "prepareBlockEntityData", at = @At("HEAD"), cancellable = true)
    private static void bntfix$fullNbt(Level level, BlockState blockState, BlockEntity blockEntity,
                                       CallbackInfoReturnable<CompoundTag> cir) {
        if (blockState != null && blockEntity != null && level != null
            && (blockState.getBlock() instanceof BntFlangedCogwheelBlock
                || blockState.getBlock() instanceof HiddenCogwheelBlock)) {
            cir.setReturnValue(blockEntity.saveWithFullMetadata((HolderLookup.Provider) level.registryAccess()));
        }
    }
}
