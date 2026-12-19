package dev.feks.allfixmod.mixin;

import dev.feks.allfixmod.SubLevelClipFix;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Routes the shell ray in AbstractCannonProjectile#clipAndDamage through
 * SubLevelClipFix, which adds the sub-level traces Sable's clip overwrite
 * skips when the shell starts outside a build's plot region. Only the
 * COLLIDER trace is enhanced; the fluid (OUTLINE) trace stays untouched.
 *
 * require = 0: if a future CBC update changes clipAndDamage, the game must
 * keep working without the fix (see README troubleshooting guide).
 */
@Mixin(targets = "rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile", remap = false)
public class SubLevelClipMixin {

    @Redirect(method = "clipAndDamage",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"),
            require = 0)
    private static BlockHitResult allfix$subLevelClip(BlockGetter instance, ClipContext ctx) {
        if (ctx.getBlock() != ClipContext.Block.COLLIDER || !(instance instanceof ServerLevel level)) {
            return instance.clip(ctx);
        }
        try {
            return SubLevelClipFix.clip(level, ctx);
        } catch (Throwable t) {
            return instance.clip(ctx);
        }
    }
}
