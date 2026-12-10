package dev.feks.bntfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Bits 'n' Tracks 1.0.3.1 ships with bits_n_tracks_build.properties
 * ("debugTools=false"), which disables the author's built-in physics tuning
 * screen ("Open physics tuning", default key J) and the keybind itself.
 * This unlocks it so suspension stiffness/damping/impulse can be tuned
 * in-game (and via config/bitsntracks-physics-tuning.json).
 */
@Mixin(targets = "dev.qwxon.bitsntracks.BntBuildConfig", remap = false)
public class BntDebugToolsUnlockMixin {

    @ModifyReturnValue(method = "debugToolsEnabled", at = @At("RETURN"), require = 0, remap = false)
    private static boolean bntfix$unlockPhysicsTuning(boolean original) {
        return true;
    }
}
