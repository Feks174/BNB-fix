package dev.feks.bntfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Меню Physics Tuning (J) полностью отключено: настройки подвески гусениц
 * зафиксированы едиными хорошими значениями для всех (см.
 * BntTrackSuspensionDefaultsMixin), поэтому меню больше никому не нужно.
 *
 * BntDebugToolsUnlockMixin принудительно включает debugToolsEnabled() — этот
 * миксин модифицирует результат вызова на call-site внутри onClientTick,
 * так что регистрация клавиш (register()) не затрагивается.
 */
@Mixin(targets = "dev.qwxon.bitsntracks.client.BntClientKeyMappings", remap = false)
public class BntTuningKeyGateMixin {

    @ModifyExpressionValue(method = "onClientTick",
            at = @At(value = "INVOKE",
                     target = "Ldev/qwxon/bitsntracks/BntBuildConfig;debugToolsEnabled()Z"),
            require = 0, remap = false)
    private static boolean bntfix$disableTuningScreen(boolean original) {
        return false;
    }
}
