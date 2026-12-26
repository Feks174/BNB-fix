package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.aabb;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.autoCull;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.cull;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.vec3;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.DOWN;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.EAST;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.NORTH;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.SOUTH;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.UP;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.WEST;

/**
 * Model core for the fillable corner. Canonical geometry (FACING = SOUTH,
 * HALF = bottom): octant x 0..8, y 0..8, z 8..16; cavity as three slabs.
 */
public class FillableCornerModelCore extends FillableModelCore {

    @Override
    public void emitCopycatQuads(String key, BlockState state, CopycatRenderContext context, BlockState material) {
        int facing = (int) state.getValue(FillableCornerBlock.FACING).toYRot();
        boolean top = state.getValue(FillableCornerBlock.HALF) == net.minecraft.world.level.block.state.properties.Half.TOP;
        AssemblyTransform transform = t -> t.rotateY(facing).flipY(top);
        if (FillableCopycatBlock.PART_SHAPE.equals(key)) {
            context.assemblePiece(transform, vec3(0, 0, 8), aabb(8, 8, 8), cull(EAST | UP | NORTH), autoCull());
        } else {
            context.assemblePiece(transform, vec3(0, 8, 0), aabb(16, 8, 16), cull(DOWN), autoCull());
            context.assemblePiece(transform, vec3(0, 0, 0), aabb(16, 8, 8), cull(UP | SOUTH), autoCull());
            context.assemblePiece(transform, vec3(8, 0, 8), aabb(8, 8, 8), cull(NORTH | WEST | UP), autoCull());
        }
    }
}
