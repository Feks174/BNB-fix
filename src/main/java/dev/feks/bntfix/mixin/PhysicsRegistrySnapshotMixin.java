package dev.feks.bntfix.mixin;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.qwxon.bitsntracks.physics.BntPhysicsEvents;
import dev.qwxon.bitsntracks.physics.BntPhysicsRegistry;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Bits 'n' Tracks bug (crash during Sable physics tick):
 * BntPhysicsEvents.onPhysicsTick iterates the LIVE BntPhysicsRegistry set while
 * the loop body itself removes entries from it (kbe.isRemoved() ->
 * BntPhysicsRegistry.remove(kbe); wheel swaps/rebuilds can also add/remove).
 * Modifying a fastutil ObjectOpenHashSet during iteration rehashes it and the
 * iterator dies with ArrayIndexOutOfBoundsException (e.g. "Index 97 out of
 * bounds for length 65"), crashing the server thread.
 * Fix: iterate over a snapshot instead.
 *
 * Memory note: the snapshot buffer is a single reused ArrayList. Allocating a
 * fresh ArrayList every physics tick (20/s per level) only produces garbage
 * that a small heap has to GC away, so on low-RAM setups we reuse one buffer.
 * This is safe because onPhysicsTick fully consumes the collection within the
 * call (the redirect returns it to the same method that then iterates it).
 */
@Mixin(value = BntPhysicsEvents.class, remap = false)
public class PhysicsRegistrySnapshotMixin {

    @Unique
    private static final ArrayList<KineticBlockEntity> bntfix$buffer = new ArrayList<>();

    @Redirect(method = "onPhysicsTick", require = 0, at = @At(value = "INVOKE",
        target = "Ldev/qwxon/bitsntracks/physics/BntPhysicsRegistry;getEnabled(Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Collection;"))
    private static Collection<KineticBlockEntity> bntfix$snapshotEnabledWheels(ServerLevel level) {
        bntfix$buffer.clear();
        bntfix$buffer.addAll(BntPhysicsRegistry.getEnabled(level));
        return bntfix$buffer;
    }
}
