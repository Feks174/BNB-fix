package dev.feks.bntfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Fix for the "Explosion Overhaul" (vinlanx, 0.2.3.0) async crater pipeline.
 *
 * By default EO applies its crater with direct writes into LevelChunkSection
 * (enableDirectChunkWrites = true), completely bypassing Level#setBlock. Two
 * consequences:
 *  1. Sable's block-change hook (SableCommonEvents.handleBlockChange, called
 *     from LevelChunk#setBlockState) never fires, so the physics system keeps
 *     collision data of the pre-explosion terrain - physical contraptions
 *     keep "riding" on blocks that no longer exist.
 *  2. No neighbor updates / scheduled ticks: floating blocks, hanging water,
 *     sand that never falls.
 *
 * Fix: force the non-direct (proper setBlock) application path and re-add
 * the neighbor-update flag so the world reacts like a vanilla explosion.
 * The synchronous fallback path of EO already uses Level#setBlock(pos, air, 2),
 * the redirect upgrades it to flag 3 (UPDATE_ALL).
 */
@Mixin(targets = "com.vinlanx.explosionoverhaul.AsyncCraterManager$Job", remap = false)
public class EOAsyncCraterWritesMixin {

    /**
     * ordinal 0 of ModConfigSpec$BooleanValue.get() inside applyBatch() is
     * "direct = Config.COMMON.enableDirectChunkWrites.get()" (verified against
     * 0.2.3.0 bytecode); all other config reads use IntValue/DoubleValue owners.
     */
    @Redirect(method = "applyBatch",
            at = @At(value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;get()Ljava/lang/Object;",
                    ordinal = 0),
            require = 0)
    private Object bntfix$noDirectChunkWrites(ModConfigSpec.BooleanValue config) {
        return Boolean.FALSE;
    }

    @Redirect(method = "applyBatch",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"),
            require = 0)
    private boolean bntfix$setBlockWithNeighborUpdates(ServerLevel level, BlockPos pos, BlockState state, int flags) {
        return level.setBlock(pos, state, flags | 1);
    }
}
