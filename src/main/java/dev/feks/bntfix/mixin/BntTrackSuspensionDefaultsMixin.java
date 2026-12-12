package dev.feks.bntfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.qwxon.bitsntracks.physics.BntPhysicsTuning;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Умные дефолты подвески гусениц.
 *
 * Заводской дефолт демпфирования гусениц 0.0 — пружина без демпфера, из-за этого
 * гусеничная техника прыгает стоя на месте и козлит на каждой неровности.
 * Если демпфирование не настроено (равно заводскому 0.0), подставляем 0.3:
 * при пружине 0.5 это близко к критическому затуханию — колебания гасятся
 * сразу, подвеска остаётся мягкой. Ручные настройки (любое значение != 0.0)
 * не трогаются. Чтобы всё же выключить демпфер, поставьте 0.01.
 */
@Mixin(value = BntPhysicsTuning.class, remap = false)
public class BntTrackSuspensionDefaultsMixin {

    @ModifyReturnValue(method = "getTrackDampingMultiplier", at = @At("RETURN"), remap = false, require = 0)
    private static double bntfix$defaultTrackDamping(double original) {
        return original == 0.0 ? 0.3 : original;
    }
}
