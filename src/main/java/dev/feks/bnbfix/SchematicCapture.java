package dev.feks.bnbfix;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.qwxon.bitsntracks.access.KineticBlockEntityPhysicsAccess;
import dev.qwxon.bitsntracks.content.BntFlangedCogwheelBlockEntity;
import dev.qwxon.bitsntracks.content.kinetics.cogwheel_chain.BntBeltRefit;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Captures the saved wheel settings (alignment offsets, route side, belt tension,
 * tuning levels, ...) that arrive with every printed schematic block and re-applies
 * them after the Bits 'n' Tracks chain rebuild has settled.
 */
public final class SchematicCapture {
    private static final int QUIESCE_TICKS = 60;   // 3s without new prints before restoring
    private static final int MAX_AGE_TICKS = 2400; // never keep captures longer than 2 minutes

    private record Captured(CompoundTag tag, long tick, long lastUpdate) {}

    private static final Map<ResourceKey<Level>, Map<BlockPos, Captured>> PENDING = new HashMap<>();

    private SchematicCapture() {
    }

    public static void capture(Level level, BlockPos pos, CompoundTag data) {
        if (!(level instanceof ServerLevel serverLevel) || data == null) {
            return;
        }
        Map<BlockPos, Captured> map =
            PENDING.computeIfAbsent(serverLevel.dimension(), k -> new HashMap<>());
        long now = serverLevel.getGameTime();
        Captured previous = map.put(pos.immutable(), new Captured(data.copy(), now, now));
        if (previous == null) {
            BnbFix.LOGGER.info("[BNB-fix] captured saved wheel settings at {} ({})", pos.toShortString(),
                serverLevel.dimension().location());
        }
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (PENDING.isEmpty()) {
            return;
        }
        for (Map.Entry<ResourceKey<Level>, Map<BlockPos, Captured>> entry : PENDING.entrySet()) {
            Map<BlockPos, Captured> map = entry.getValue();
            if (map.isEmpty()) {
                continue;
            }
            ServerLevel level = server.getLevel(entry.getKey());
            if (level == null) {
                continue;
            }
            long now = level.getGameTime();
            long lastUpdate = 0L;
            long oldest = Long.MAX_VALUE;
            for (Captured captured : map.values()) {
                lastUpdate = Math.max(lastUpdate, captured.lastUpdate());
                oldest = Math.min(oldest, captured.tick());
            }
            boolean quiesced = now - lastUpdate >= QUIESCE_TICKS;
            boolean expired = now - oldest >= MAX_AGE_TICKS;
            if (!quiesced && !expired) {
                continue;
            }
            restore(level, map);
            map.clear();
        }
        PENDING.entrySet().removeIf(e -> e.getValue().isEmpty());
    }

    private static void restore(ServerLevel level, Map<BlockPos, Captured> map) {
        int applied = 0;
        int skipped = 0;
        int missing = 0;
        for (Map.Entry<BlockPos, Captured> entry : map.entrySet()) {
            BlockPos pos = entry.getKey();
            if (!level.isLoaded(pos)) {
                missing++;
                continue;
            }
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof BntFlangedCogwheelBlockEntity cog)) {
                missing++;
                continue;
            }
            CompoundTag tag = entry.getValue().tag();
            if (!differs(cog, tag)) {
                skipped++;
                continue;
            }
            be.loadWithComponents(tag, level.registryAccess());
            be.setChanged();
            if (be instanceof KineticBlockEntity kinetic) {
                kinetic.sendData();
            }
            BntBeltRefit.refit(level, pos);
            applied++;
        }
        if (applied > 0 || missing > 0) {
            BnbFix.LOGGER.info("[BNB-fix] restored wheel settings: applied={} skipped={} missing={}",
                applied, skipped, missing);
        }
    }

    private static boolean differs(BlockEntity be, CompoundTag tag) {
        if (!(be instanceof KineticBlockEntityPhysicsAccess access)) {
            return false;
        }
        if (Math.abs(access.bnt$getAlignmentOffsetX() - tag.getFloat("BntAlignmentOffsetX")) > 1.0E-4f
            || Math.abs(access.bnt$getAlignmentOffsetY() - tag.getFloat("BntAlignmentOffsetY")) > 1.0E-4f
            || Math.abs(access.bnt$getAlignmentOffsetZ() - tag.getFloat("BntAlignmentOffsetZ")) > 1.0E-4f) {
            return true;
        }
        int savedRoute = tag.contains("BntTrackRouteSide") ? tag.getInt("BntTrackRouteSide") : -1;
        if (access.bnt$getTrackRouteSide() != savedRoute) {
            return true;
        }
        if (access.bnt$isHiddenByLever() != tag.getBoolean("BntHiddenByLever")) {
            return true;
        }
        float savedTension = tag.contains("BntBeltTension") ? tag.getFloat("BntBeltTension") : 1.0f;
        return Math.abs(access.bnt$getBeltTension() - savedTension) > 1.0E-3f;
    }
}
