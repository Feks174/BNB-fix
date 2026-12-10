package dev.feks.bntfix.mixin;

import dev.qwxon.bitsntracks.content.CogAlignmentLeverItem;
import net.minecraft.client.Minecraft;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Physics Tuning screen (J) opens only while the player holds the original
 * Cog Alignment Lever from Bits 'n' Tracks (main or off hand).
 *
 * Note: BntDebugToolsUnlockMixin already forces debugToolsEnabled() itself to
 * true; this mixin modifies the RESULT of that call at the call-site inside
 * onClientTick, so key registration (register()) is unaffected.
 */
@Mixin(targets = "dev.qwxon.bitsntracks.client.BntClientKeyMappings", remap = false)
public class BntTuningKeyGateMixin {

    @ModifyExpressionValue(method = "onClientTick",
            at = @At(value = "INVOKE",
                     target = "Ldev/qwxon/bitsntracks/BntBuildConfig;debugToolsEnabled()Z"),
            require = 0, remap = false)
    private static boolean bntfix$requireCogAlignmentLever(boolean original) {
        if (!original) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return false;
        }
        return minecraft.player.getMainHandItem().getItem() instanceof CogAlignmentLeverItem
                || minecraft.player.getOffhandItem().getItem() instanceof CogAlignmentLeverItem;
    }
}
