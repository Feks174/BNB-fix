package dev.feks.allfixmod.mixin;

import dev.feks.allfixmod.SubLevelClipFix;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Routes the shell ray in AbstractCannonProjectile#clipAndDamage through
 * SubLevelClipFix, which adds the sub-level traces Sable's clip overwrite
 * skips when the shell starts outside a build's plot region. Only the first
 * clip call (the COLLIDER block trace) is enhanced; the second call (the
 * p==0 fluid trace, OUTLINE/ANY) stays untouched. The two call sites are
 * told apart by ordinal - vanilla ClipContext has no block getter.
 *
 * require = 0: if a future CBC update changes clipAndDamage, the game must
 * keep working without the fix (see README troubleshooting guide).
 */
@Mixin(targets = "rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile", remap = false)
public class SubLevelClipMixin {

    @Redirect(method = "clipAndDamage",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;",
                    ordinal = 0),
            require = 0)
    private static BlockHitResult allfix$subLevelClip(net.minecraft.world.level.Level instance, ClipContext ctx) {
        try {
            return SubLevelClipFix.clip((ServerLevel) instance, ctx);
        } catch (Throwable t) {
            return instance.clip(ctx);
        }
    }

    @Redirect(method = "clipAndDamage",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;",
                    ordinal = 1),
            require = 0)
    private static BlockHitResult allfix$fluidClip(net.minecraft.world.level.Level instance, ClipContext ctx) {
        return instance.clip(ctx);
    }
}
