package dev.feks.allfixmod;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Sub-level aware ray tracing for CBC cannon shells.
 *
 * Sable already overwrites BlockGetter#clip with a sub-level aware version,
 * but its per-sub-level trace is skipped whenever the trace start does not
 * lie inside that sub-level's plot region (chunk based containment check),
 * which drops hits for shells fired from further away and produces hits "in
 * strange places". This fix traces every sub-level whose world bounds the
 * shell segment intersects, without the containment requirement, and accepts
 * a sub-level hit only when the hit block actually belongs to that build
 * (anti cross-plot contamination). The result has the same shape as Sable's
 * own trace (block position in plot space), so CBC's existing transformers
 * (CBCCompatTransformers.transformVec3 -> world position) and
 * calculateBlockPenetration (state lookup and destruction in plot space)
 * keep working unchanged.
 */
public final class SubLevelClipFix {

    private SubLevelClipFix() {}

    public static BlockHitResult clip(ServerLevel level, ClipContext ctx) {
        BlockHitResult base = level.clip(ctx);
        try {
            Vec3 from = unplot(level, ctx.getFrom());
            Vec3 to = unplot(level, ctx.getTo());
            double bestDist = distanceSqToStart(level, base, from);
            BlockHitResult best = base;
            for (SubLevel sub : Sable.HELPER.getAllIntersecting(level, new BoundingBox3d(from, to))) {
                try {
                    if (sub == null || sub.isRemoved() || sub.getLevel() == null) {
                        continue;
                    }
                    Vec3 pFrom = sub.logicalPose().transformPositionInverse(from);
                    Vec3 pTo = sub.logicalPose().transformPositionInverse(to);
                    BlockHitResult r = traverse(level, pFrom, pTo, ctx);
                    if (r.getType() == HitResult.Type.MISS) {
                        continue;
                    }
                    if (Sable.HELPER.getContaining(level, (net.minecraft.core.Position) r.getBlockPos()) != sub) {
                        continue;
                    }
                    double d = from.distanceToSqr(sub.logicalPose().transformPosition(r.getLocation()));
                    if (d < bestDist) {
                        best = r;
                        bestDist = d;
                    }
                } catch (Throwable ignored) {
                }
            }
            return best;
        } catch (Throwable t) {
            return base;
        }
    }

    /** Sable semantics: an entity standing on a build stores plot coordinates, convert them back to world space. */
    private static Vec3 unplot(ServerLevel level, Vec3 pos) {
        SubLevel sub = Sable.HELPER.getContaining(level, pos);
        if (sub == null) {
            return pos;
        }
        try {
            return sub.logicalPose().transformPosition(pos);
        } catch (Throwable t) {
            return pos;
        }
    }

    /** Distance (squared) from the world-space trace start to the hit, mapping plot-space hits back to world space. */
    private static double distanceSqToStart(ServerLevel level, BlockHitResult hit, Vec3 fromWorld) {
        if (hit.getType() == HitResult.Type.MISS) {
            return Double.MAX_VALUE;
        }
        Vec3 loc = hit.getLocation();
        SubLevel owner = Sable.HELPER.getContaining(level, loc);
        if (owner != null) {
            try {
                loc = owner.logicalPose().transformPosition(loc);
            } catch (Throwable ignored) {
            }
        }
        return fromWorld.distanceToSqr(loc);
    }

    /** Same block/fluid traversal vanilla BlockGetter#clip uses (and Sable's overwrite replicates). */
    private static BlockHitResult traverse(BlockGetter bg, Vec3 from, Vec3 to, ClipContext ctx) {
        return BlockGetter.traverseBlocks(from, to, ctx, (c, pos) -> {
            BlockState state = bg.getBlockState(pos);
            FluidState fluid = bg.getFluidState(pos);
            VoxelShape shape = c.getBlockShape(state, bg, pos);
            BlockHitResult hit = bg.clipWithInteractionOverride(from, to, pos, shape, state);
            VoxelShape fluidShape = c.getFluidShape(fluid, bg, pos);
            BlockHitResult fluidHit = fluidShape.clip(from, to, pos);
            double dBlock = hit == null ? Double.MAX_VALUE : from.distanceToSqr(hit.getLocation());
            double dFluid = fluidHit == null ? Double.MAX_VALUE : from.distanceToSqr(fluidHit.getLocation());
            return dBlock <= dFluid ? hit : fluidHit;
        }, c -> {
            Vec3 diff = from.subtract(to);
            return BlockHitResult.miss(to, Direction.getNearest(diff.x, diff.y, diff.z), BlockPos.containing(to));
        });
    }
}
