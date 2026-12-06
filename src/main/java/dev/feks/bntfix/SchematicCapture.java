package dev.feks.bntfix;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.qwxon.bitsntracks.access.KineticBlockEntityPhysicsAccess;
import dev.qwxon.bitsntracks.content.BntFlangedCogwheelBlockEntity;
import dev.qwxon.bitsntracks.content.HiddenCogwheelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Captures the saved wheel settings (alignment offsets, hidden-by-lever flag,
 * ...) that arrive with every printed schematic block and re-applies them after
 * the Bits 'n' Tracks chain rebuild has settled.
 */
public final class SchematicCapture {
    private static final int QUIESCE_TICKS = 60;   // 3s without new prints before restoring
    private static final int MAX_AGE_TICKS = 2400; // never keep captures longer than 2 minutes
    private static final int VERIFY_DELAY_TICKS = 60; // re-check restored values 3s later

    private record Captured(CompoundTag tag, long tick, long lastUpdate) {}

    private record Expected(float x, float y, float z, boolean hidden, long dueTick) {}

    private static final Map<ResourceKey<Level>, Map<BlockPos, Captured>> PENDING = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<BlockPos, Expected>> VERIFY = new HashMap<>();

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
            BntFix.LOGGER.info("[BnT-fix] captured at {} offsets=({}, {}, {}) hidden={} physics={} ({})",
                pos.toShortString(),
                data.getFloat("BntAlignmentOffsetX"), data.getFloat("BntAlignmentOffsetY"),
                data.getFloat("BntAlignmentOffsetZ"), data.getBoolean("BntHiddenByLever"),
                data.getBoolean("BntPhysicsEnabled"), serverLevel.dimension().location());
        }
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (PENDING.isEmpty() && VERIFY.isEmpty()) {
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
        verify(server);
    }

    private static void verify(MinecraftServer server) {
        Iterator<Map.Entry<ResourceKey<Level>, Map<BlockPos, Expected>>> outer =
            VERIFY.entrySet().iterator();
        while (outer.hasNext()) {
            Map.Entry<ResourceKey<Level>, Map<BlockPos, Expected>> entry = outer.next();
            ServerLevel level = server.getLevel(entry.getKey());
            if (level == null) {
                outer.remove();
                continue;
            }
            long now = level.getGameTime();
            for (Map.Entry<BlockPos, Expected> v : entry.getValue().entrySet()) {
                Expected expected = v.getValue();
                if (now < expected.dueTick()) {
                    continue;
                }
                BlockPos pos = v.getKey();
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof KineticBlockEntityPhysicsAccess access) {
                    boolean drifted =
                        Math.abs(access.bnt$getAlignmentOffsetX() - expected.x()) > 1.0E-4f
                        || Math.abs(access.bnt$getAlignmentOffsetY() - expected.y()) > 1.0E-4f
                        || Math.abs(access.bnt$getAlignmentOffsetZ() - expected.z()) > 1.0E-4f
                        || access.bnt$isHiddenByLever() != expected.hidden();
                    if (drifted) {
                        BntFix.LOGGER.warn(
                            "[BnT-fix] REVERTED after restore at {}: now=({}, {}, {}) hidden={} expected=({}, {}, {}) hidden={} - something overwrites settings after print",
                            pos.toShortString(),
                            access.bnt$getAlignmentOffsetX(), access.bnt$getAlignmentOffsetY(),
                            access.bnt$getAlignmentOffsetZ(), access.bnt$isHiddenByLever(),
                            expected.x(), expected.y(), expected.z(), expected.hidden());
                    } else {
                        BntFix.LOGGER.info("[BnT-fix] verified intact at {}", pos.toShortString());
                    }
                }
            }
            entry.getValue().entrySet().removeIf(v -> now >= v.getValue().dueTick());
            if (entry.getValue().isEmpty()) {
                outer.remove();
            }
        }
    }

    private static void restore(ServerLevel level, Map<BlockPos, Captured> map) {
        int applied = 0;
        int skipped = 0;
        int missing = 0;
        Map<BlockPos, Expected> verify = VERIFY.computeIfAbsent(level.dimension(), k -> new HashMap<>());
        long now = level.getGameTime();
        for (Map.Entry<BlockPos, Captured> entry : map.entrySet()) {
            BlockPos pos = entry.getKey();
            if (!level.isLoaded(pos)) {
                missing++;
                continue;
            }
            BlockEntity be = level.getBlockEntity(pos);
            boolean bntWheel = be instanceof BntFlangedCogwheelBlockEntity
                || level.getBlockState(pos).getBlock() instanceof HiddenCogwheelBlock;
            if (!bntWheel) {
                missing++;
                continue;
            }
            CompoundTag tag = entry.getValue().tag();
            if (!differs(be, tag)) {
                skipped++;
                continue;
            }
            be.loadWithComponents(tag, level.registryAccess());
            be.setChanged();
            if (be instanceof KineticBlockEntity kinetic) {
                kinetic.sendData();
            }
            refitBeltIfAvailable(level, pos);
            verify.put(pos.immutable(), new Expected(
                tag.getFloat("BntAlignmentOffsetX"), tag.getFloat("BntAlignmentOffsetY"),
                tag.getFloat("BntAlignmentOffsetZ"), tag.getBoolean("BntHiddenByLever"),
                now + VERIFY_DELAY_TICKS));
            applied++;
        }
        if (applied > 0 || missing > 0) {
            BntFix.LOGGER.info("[BnT-fix] restored wheel settings: applied={} skipped={} missing={}",
                applied, skipped, missing);
        }
    }

    /**
     * Belt refit exists only in Bits 'n' Tracks CE (3.x); on the original mod
     * (1.x) this is a no-op. Invoked reflectively to support both lines.
     */
    private static void refitBeltIfAvailable(ServerLevel level, BlockPos pos) {
        try {
            Class<?> refit = Class.forName(
                "dev.qwxon.bitsntracks.content.kinetics.cogwheel_chain.BntBeltRefit", false,
                SchematicCapture.class.getClassLoader());
            refit.getMethod("refit", Level.class, BlockPos.class).invoke(null, level, pos);
        } catch (ClassNotFoundException notCe) {
            // original Bits 'n' Tracks: nothing to refit
        } catch (Exception e) {
            BntFix.LOGGER.warn("[BnT-fix] belt refit failed at {}: {}", pos.toShortString(), e.toString());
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
        return access.bnt$isHiddenByLever() != tag.getBoolean("BntHiddenByLever");
    }
}
