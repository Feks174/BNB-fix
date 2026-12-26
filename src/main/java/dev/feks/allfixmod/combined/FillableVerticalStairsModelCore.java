package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.aabb;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.autoCull;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.cull;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.vec3;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.EAST;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.NORTH;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.SOUTH;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.WEST;

/**
 * Model core for the fillable vertical stairs. Canonical geometry (FACING =
 * NORTH): wall z 0..8, step x 8..16 z 8..16, cavity x 0..8 z 8..16.
 */
public class FillableVerticalStairsModelCore extends FillableModelCore {

    @Override
    public void emitCopycatQuads(String key, BlockState state, CopycatRenderContext context, BlockState material) {
        int facing = (int) state.getValue(FillableVerticalStairsBlock.FACING).toYRot();
        int rot = (facing + 180) % 360;
        AssemblyTransform transform = t -> t.rotateY(rot);
        if (FillableCopycatBlock.PART_SHAPE.equals(key)) {
            context.assemblePiece(transform, vec3(0, 0, 0), aabb(16, 16, 8), cull(SOUTH), autoCull());
            context.assemblePiece(transform, vec3(8, 0, 8), aabb(8, 16, 8), cull(NORTH | WEST), autoCull());
        } else {
            context.assemblePiece(transform, vec3(0, 0, 8), aabb(8, 16, 8), cull(NORTH | EAST), autoCull());
        }
    }
}
