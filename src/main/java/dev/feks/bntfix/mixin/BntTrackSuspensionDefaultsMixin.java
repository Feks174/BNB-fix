package dev.feks.bntfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.qwxon.bitsntracks.physics.BntPhysicsTuning;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Единые хорошие настройки подвески гусениц, одинаковые для всех на сервере.
 *
 * Значения зафиксированы на уровне геттеров BntPhysicsTuning — именно их читает
 * физика при обработке колёс, поэтому правка config/bitsntracks-physics-tuning.json
 * вручную больше ничего не меняет.
 *
 * Пружина 0.5 + демпфирование 0.3 = близкое к критическому затухание: техника
 * не скачет стоя на месте и не козлит на неровностях. Лимит импульса 1.0 и
 * сцепление 3.0 — заводские.
 */
@Mixin(value = BntPhysicsTuning.class, remap = false)
public class BntTrackSuspensionDefaultsMixin {

    @ModifyReturnValue(method = "getTrackSpringMultiplier", at = @At("RETURN"), remap = false, require = 0)
    private static double bntfix$lockSpring(double original) {
        return 0.5;
    }

    @ModifyReturnValue(method = "getTrackDampingMultiplier", at = @At("RETURN"), remap = false, require = 0)
    private static double bntfix$lockDamping(double original) {
        return 0.3;
    }

    @ModifyReturnValue(method = "getTrackMaxImpulseMultiplier", at = @At("RETURN"), remap = false, require = 0)
    private static double bntfix$lockMaxImpulse(double original) {
        return 1.0;
    }

    @ModifyReturnValue(method = "getTrackFrictionMultiplier", at = @At("RETURN"), remap = false, require = 0)
    private static double bntfix$lockFriction(double original) {
        return 3.0;
    }

    @ModifyReturnValue(method = "getBaseSuspensionStrength", at = @At("RETURN"), remap = false, require = 0)
    private static double bntfix$lockBaseStrength(double original) {
        return 2.0;
    }
}
