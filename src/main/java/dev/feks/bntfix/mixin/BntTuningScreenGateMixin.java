package dev.feks.bntfix.mixin;

import java.util.Locale;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restricts the BnT physics tuning screen:
 * only Spring, Damping and Grip/Friction stay editable, for both cogwheels
 * and tracks. Every other parameter is dimmed, disabled and forced back to
 * the mod's built-in defaults on open and on every save.
 */
@Mixin(targets = "dev.qwxon.bitsntracks.client.BntPhysicsTuningScreen", remap = false)
public class BntTuningScreenGateMixin {

    @Shadow(remap = false) private EditBox tinyRadiusBox;
    @Shadow(remap = false) private EditBox smallRadiusBox;
    @Shadow(remap = false) private EditBox mediumRadiusBox;
    @Shadow(remap = false) private EditBox largeRadiusBox;
    @Shadow(remap = false) private EditBox tinyTrackRadiusBox;
    @Shadow(remap = false) private EditBox smallTrackRadiusBox;
    @Shadow(remap = false) private EditBox mediumTrackRadiusBox;
    @Shadow(remap = false) private EditBox largeTrackRadiusBox;
    @Shadow(remap = false) private EditBox tinyOffsetBox;
    @Shadow(remap = false) private EditBox smallOffsetBox;
    @Shadow(remap = false) private EditBox mediumOffsetBox;
    @Shadow(remap = false) private EditBox largeOffsetBox;
    @Shadow(remap = false) private EditBox tinyVisualOffsetBox;
    @Shadow(remap = false) private EditBox smallVisualOffsetBox;
    @Shadow(remap = false) private EditBox mediumVisualOffsetBox;
    @Shadow(remap = false) private EditBox largeVisualOffsetBox;
    @Shadow(remap = false) private EditBox tinyRpmBox;
    @Shadow(remap = false) private EditBox smallRpmBox;
    @Shadow(remap = false) private EditBox mediumRpmBox;
    @Shadow(remap = false) private EditBox largeRpmBox;
    @Shadow(remap = false) private EditBox baseSuspensionStrengthBox;
    @Shadow(remap = false) private EditBox cogwheelMaxImpulseBox;
    @Shadow(remap = false) private EditBox trackMaxImpulseBox;
    @Shadow(remap = false) private Button cogwheelSuspensionBtn;
    @Shadow(remap = false) private Button trackSuspensionBtn;
    @Shadow(remap = false) private Button showRaycastVisualsBtn;
    @Shadow(remap = false) private Button ignoreVehicleWeightBtn;
    @Shadow(remap = false) private boolean cogwheelSuspensionEnabled;
    @Shadow(remap = false) private boolean trackSuspensionEnabled;
    @Shadow(remap = false) private boolean showRaycastVisuals;
    @Shadow(remap = false) private boolean ignoreVehicleWeightForDrive;

    @Unique
    private static String bntfix$fmt(double v) {
        return String.format(Locale.ROOT, "%.3f", v).replaceAll("0+$", "").replaceAll("\\.$", ".0");
    }

    @Unique
    private static void bntfix$lock(AbstractWidget widget) {
        if (widget != null) {
            widget.setActive(false);
            widget.setFocused(false);
            widget.setAlpha(0.35f);
        }
    }

    /** Reset every non-editable parameter to BnT's built-in defaults. */
    @Unique
    private void bntfix$resetDisallowed() {
        tinyRadiusBox.setValue(bntfix$fmt(0.25));
        smallRadiusBox.setValue(bntfix$fmt(0.5));
        mediumRadiusBox.setValue(bntfix$fmt(0.75));
        largeRadiusBox.setValue(bntfix$fmt(0.8));
        tinyTrackRadiusBox.setValue(bntfix$fmt(0.35));
        smallTrackRadiusBox.setValue(bntfix$fmt(0.55));
        mediumTrackRadiusBox.setValue(bntfix$fmt(0.74));
        largeTrackRadiusBox.setValue(bntfix$fmt(1.1));
        tinyOffsetBox.setValue(bntfix$fmt(-0.1));
        smallOffsetBox.setValue(bntfix$fmt(-0.08));
        mediumOffsetBox.setValue(bntfix$fmt(0.0));
        largeOffsetBox.setValue(bntfix$fmt(0.1));
        tinyVisualOffsetBox.setValue(bntfix$fmt(0.07));
        smallVisualOffsetBox.setValue(bntfix$fmt(0.09));
        mediumVisualOffsetBox.setValue(bntfix$fmt(0.0));
        largeVisualOffsetBox.setValue(bntfix$fmt(0.45));
        tinyRpmBox.setValue(bntfix$fmt(2.0));
        smallRpmBox.setValue(bntfix$fmt(2.32));
        mediumRpmBox.setValue(bntfix$fmt(3.1));
        largeRpmBox.setValue(bntfix$fmt(7.0));
        baseSuspensionStrengthBox.setValue(bntfix$fmt(2.0));
        cogwheelMaxImpulseBox.setValue(bntfix$fmt(0.0));
        trackMaxImpulseBox.setValue(bntfix$fmt(1.0));
    }

    @Inject(method = "init", at = @At("TAIL"), require = 0, remap = false)
    private void bntfix$lockWidgets(CallbackInfo ci) {
        bntfix$resetDisallowed();

        AbstractWidget[] locked = {
                tinyRadiusBox, smallRadiusBox, mediumRadiusBox, largeRadiusBox,
                tinyTrackRadiusBox, smallTrackRadiusBox, mediumTrackRadiusBox, largeTrackRadiusBox,
                tinyOffsetBox, smallOffsetBox, mediumOffsetBox, largeOffsetBox,
                tinyVisualOffsetBox, smallVisualOffsetBox, mediumVisualOffsetBox, largeVisualOffsetBox,
                tinyRpmBox, smallRpmBox, mediumRpmBox, largeRpmBox,
                baseSuspensionStrengthBox,
                cogwheelMaxImpulseBox, trackMaxImpulseBox,
                cogwheelSuspensionBtn, trackSuspensionBtn,
                showRaycastVisualsBtn, ignoreVehicleWeightBtn
        };
        for (AbstractWidget widget : locked) {
            bntfix$lock(widget);
        }

        cogwheelSuspensionEnabled = false;
        trackSuspensionEnabled = false;
        showRaycastVisuals = false;
        ignoreVehicleWeightForDrive = true;
    }

    @Inject(method = "saveFields", at = @At("HEAD"), require = 0, remap = false)
    private void bntfix$forceDefaultsOnSave(CallbackInfo ci) {
        bntfix$resetDisallowed();
        cogwheelSuspensionEnabled = false;
        trackSuspensionEnabled = false;
        showRaycastVisuals = false;
        ignoreVehicleWeightForDrive = true;
    }
}
