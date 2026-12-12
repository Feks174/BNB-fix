package dev.feks.bntfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.qwxon.bitsntracks.physics.BntPhysicsTuning;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Вес постройки реально влияет на динамику привода.
 *
 * BntPhysicsEvents.tickPhysics считает силу привода так:
 *   driveMassScale = ignoreVehicleWeightForDrive() ? 1.0 : max(массаПостройки/числоОпорныхКолёс/10, 0.35)
 *   driveForce     = скорость * rpmМножитель * ... * 0.6 * driveMassScale * dt
 *
 * При true (нужный нам режим) сила привода на каждое колесо постоянна, поэтому
 * ускорение = сила / масса: тяжёлая техника разгоняется медленнее, медленнее
 * тормозит и охотнее катится с горки — блоки, из которых собрана постройка,
 * реально ощущаются весом.
 *
 * При false BnT масштабирует силу привода под массу постройки, и вес полностью
 * компенсируется: 100-блочная тележка и 2000-блочный танк ускоряются одинаково.
 *
 * Фиксируем true независимо от config/bitsntracks-physics-tuning.json и серверного
 * конфига (геттер возвращает то значение, которое читает физика).
 */
@Mixin(value = BntPhysicsTuning.class, remap = false)
public class BntDriveWeightDefaultsMixin {

    @ModifyReturnValue(method = "ignoreVehicleWeightForDrive", at = @At("RETURN"), remap = false, require = 0)
    private static boolean bntfix$weightAffectsDrive(boolean original) {
        return true;
    }
}
