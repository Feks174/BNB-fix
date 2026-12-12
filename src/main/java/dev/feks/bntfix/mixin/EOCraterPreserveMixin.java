package dev.feks.bntfix.mixin;

import dev.feks.bntfix.BntFix;
import dev.feks.bntfix.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Fix for "Explosion Overhaul" (vinlanx, 0.2.3.0) + Sable interaction.
 *
 * In async crater mode (enableAsyncCrater = true, the default) EO wipes the
 * whole explosion affected-block list (ExplosionEvent.Detonate -> List#clear,
 * the list IS the live Explosion#toBlow) and replaces it with its own
 * asynchronous crater pipeline. This wipes out the positions that Sable's
 * ExplosionMixin added for intersecting sub-levels (plot-local coordinates),
 * so physical contraptions hit by the explosion are never destroyed in their
 * plot storage: the terrain shows a crater while Sable physics still sees the
 * pre-explosion block field.
 *
 * This mixin snapshots every affected position that belongs to a Sable plot
 * before EO touches the list, and restores them at TAIL so vanilla
 * finalizeExplosion destroys them through the normal Level#setBlock path
 * (which fires SableCommonEvents.handleBlockChange and keeps physics,
 * floating-block controller and heat map in sync).
 */
@Mixin(targets = "com.vinlanx.explosionoverhaul.ServerExplosionHandler", remap = false)
public class EOCraterPreserveMixin {

    @Unique
    private static final List<BlockPos> bntfix$subLevelPositions = new ArrayList<>();

    @Inject(method = "onExplosion", at = @At("HEAD"), require = 0)
    private void bntfix$snapshotSubLevelBlocks(ServerLevel level, Explosion explosion, List<BlockPos> affectedBlocks, CallbackInfo ci) {
        try {
            if (affectedBlocks.isEmpty()) {
                return;
            }
            bntfix$subLevelPositions.clear();
            for (BlockPos pos : affectedBlocks) {
                if (pos != null && SableCompat.isInSubLevelPlot(level, pos)) {
                    bntfix$subLevelPositions.add(pos.immutable());
                }
            }
            if (!bntfix$subLevelPositions.isEmpty()) {
                BntFix.LOGGER.info("[BnT-fix] explosion at {}: {} affected positions belong to Sable sub-level plots",
                        explosion.center(), bntfix$subLevelPositions.size());
            }
        } catch (Throwable t) {
            // never break the explosion pipeline
        }
    }

    @Inject(method = "onExplosion", at = @At("TAIL"), require = 0)
    private void bntfix$restoreSubLevelBlocks(ServerLevel level, Explosion explosion, List<BlockPos> affectedBlocks, CallbackInfo ci) {
        try {
            if (bntfix$subLevelPositions.isEmpty()) {
                return;
            }
            // affectedBlocks can hold thousands of positions; ArrayList#contains
            // would make the restore O(n*m) - use a HashSet for O(1) lookups.
            Set<BlockPos> present = new HashSet<>(affectedBlocks);
            int restored = 0;
            for (BlockPos pos : bntfix$subLevelPositions) {
                if (present.add(pos)) {
                    affectedBlocks.add(pos);
                    restored++;
                }
            }
            bntfix$subLevelPositions.clear();
            if (restored > 0) {
                BntFix.LOGGER.info("[BnT-fix] explosion at {}: re-added {} sub-level positions cleared by EO async crater mode; "
                        + "they will now be destroyed through the proper setBlock path", explosion.center(), restored);
            }
        } catch (Throwable t) {
            // never break the explosion pipeline
        }
    }
}
