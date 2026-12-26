package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.*;

/**
 * Model core for the combined stairs + slab copycat.
 * <p>
 * Canonical geometry is built with the stair step on the south half (z 8..16),
 * then rotated by the block's FACING, exactly like CopycatStairsModelCore.
 * The two parts form a seamless full cube; shared faces between the pieces are
 * culled explicitly, external faces are auto-culled against the block boundary.
 */
public class StairsSlabModelCore extends CopycatModelCore {

    @Override
    public void registerModels(List<ModelEntry> entries) {
        registerMultiStatePart(entries, CopycatStairsSlabBlock.PART_STAIRS, false);
        registerMultiStatePart(entries, CopycatStairsSlabBlock.PART_SLAB, false);
    }

    @Override
    public void emitCopycatQuads(String key, BlockState state, CopycatRenderContext context, BlockState material) {
        int facing = (int) state.getValue(CopycatStairsSlabBlock.FACING).toYRot();
        AssemblyTransform transform = t -> t.rotateY(facing);
        if (CopycatStairsSlabBlock.PART_STAIRS.equals(key)) {
            context.assemblePiece(
                    transform,
                    vec3(0, 0, 0),
                    aabb(16, 8, 16),
                    cull(UP),
                    autoCull()
            );
            context.assemblePiece(
                    transform,
                    vec3(0, 8, 8),
                    aabb(16, 8, 8),
                    cull(DOWN | NORTH),
                    autoCull()
            );
        } else if (CopycatStairsSlabBlock.PART_SLAB.equals(key)) {
            context.assemblePiece(
                    transform,
                    vec3(0, 8, 0),
                    aabb(16, 8, 8),
                    cull(DOWN | SOUTH),
                    autoCull()
            );
        }
    }
}
