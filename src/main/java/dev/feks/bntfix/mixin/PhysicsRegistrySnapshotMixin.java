package dev.feks.bntfix.mixin;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.qwxon.bitsntracks.physics.BntPhysicsEvents;
import dev.qwxon.bitsntracks.physics.BntPhysicsRegistry;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Bits 'n' Tracks 1.0.3.1 bug (crash during Sable physics tick):
 * BntPhysicsEvents.onPhysicsTick iterates the LIVE BntPhysicsRegistry set while
 * the loop body itself removes entries from it (kbe.isRemoved() ->
 * BntPhysicsRegistry.remove(kbe); wheel swaps/rebuilds can also add/remove).
 * Modifying a fastutil ObjectOpenHashSet during iteration rehashes it and the
 * iterator dies with ArrayIndexOutOfBoundsException (e.g. "Index 97 out of
 * bounds for length 65"), crashing the server thread.
 * Fix: iterate over an immutable snapshot instead.
 */
@Mixin(value = BntPhysicsEvents.class, remap = false)
public class PhysicsRegistrySnapshotMixin {

    @Redirect(method = "onPhysicsTick", require = 0, at = @At(value = "INVOKE",
        target = "Ldev/qwxon/bitsntracks/physics/BntPhysicsRegistry;getEnabled(Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Collection;"))
    private static Collection<KineticBlockEntity> bntfix$snapshotEnabledWheels(ServerLevel level) {
        return new ArrayList<>(BntPhysicsRegistry.getEnabled(level));
    }
}
