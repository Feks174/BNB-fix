package dev.feks.allfixmod.mixin;

import dev.feks.allfixmod.PhysicalShellArmor;
import dev.ryanhcode.sable.api.physics.callback.BlockSubLevelCollisionCallback;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Equalizes the damage of physicalized shells with shells fired from a cannon.
 *
 * Mechanism (verified against CBC 5.11.7 decompile and Sable 2.0.6 API):
 * CBC registers ShellSubLevelImpactCallback on every FuzedProjectileBlock.
 * When a Sable physics object carrying fuzed shell blocks (loaded cannons of
 * tanks/ships, shells lying on a contraption) collides with anything at
 * impact velocity above 4 blocks/s (config
 * compat.sableFuzedProjectilesCanExplodeAsPhysicsObject, default true), the
 * callback detonates the shell block via FuzeItem#onBlockImpact -> detonate.
 * That detonation goes straight to ShellExplosion - no armor rules at all -
 * while a shell fired from a cannon must first pass
 * AbstractBigCannonProjectile#calculateBlockPenetration, where heavy and
 * composite armor stop it (cbccontraptiondamage rules). That is why HE
 * "as a physics object" easily wrecks blocks it could never penetrate from
 * a cannon.
 *
 * This mixin runs at HEAD of sable$onCollision:
 *  - composite armor: the detonation is always suppressed
 *    (CollisionResult.NONE, the shell block survives as a dud) - the same
 *    block is immune to shell blasts fired from a cannon;
 *  - heavy armor: the detonation is suppressed below
 *    PhysicalShellArmor.HEAVY_DETONATE_VELOCITY (a shell rolling or resting
 *    on the hull must not wreck it), and allowed above it - exactly what a
 *    cannon-fired shell does when its fuze hits heavy armor.
 * In every other case vanilla behavior is untouched: the same guards (config,
 * velocity, fuze type) still decide, and against plain steel armor or regular
 * blocks the shell detonates just like a cannon-fired one.
 *
 * require = 0: if a future CBC update renames/moves the callback, the game
 * must keep working without the fix (see README troubleshooting guide).
 */
@Mixin(targets = "rbasamoyai.createbigcannons.compat.sable.ShellSubLevelImpactCallback", remap = false)
public class ShellSubLevelImpactCallbackMixin {

    @Inject(method = "sable$onCollision", at = @At("HEAD"), cancellable = true, require = 0)
    private void allfixmod$heavyArmorStopsPhysicalizedShell(BlockPos blockPos, BlockPos otherHitPos, Vector3d hitPos,
                                                            double impactVelocity,
                                                            CallbackInfoReturnable<BlockSubLevelCollisionCallback.CollisionResult> cir) {
        try {
            if (otherHitPos == null) {
                return;
            }
            SubLevelPhysicsSystem system = SubLevelPhysicsSystem.getCurrentlySteppingSystem();
            if (system == null) {
                return;
            }
            ServerLevel level = system.getLevel();
            if (level == null || !level.hasChunkAt(otherHitPos)) {
                return;
            }
            BlockState otherState = level.getBlockState(otherHitPos);
            int tier = PhysicalShellArmor.tier(otherState);
            if (tier == PhysicalShellArmor.TIER_COMPOSITE) {
                cir.setReturnValue(BlockSubLevelCollisionCallback.CollisionResult.NONE);
            } else if (tier == PhysicalShellArmor.TIER_HEAVY
                    && impactVelocity * impactVelocity < PhysicalShellArmor.HEAVY_DETONATE_VELOCITY
                            * PhysicalShellArmor.HEAVY_DETONATE_VELOCITY) {
                cir.setReturnValue(BlockSubLevelCollisionCallback.CollisionResult.NONE);
            }
        } catch (Throwable t) {
            // never break the physics pipeline
        }
    }
}
