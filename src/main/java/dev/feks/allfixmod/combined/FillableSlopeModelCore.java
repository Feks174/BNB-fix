package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.content.copycat.slope.CopycatSlopeModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadSlope;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.aabb;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.autoCull;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.cull;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.slope;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.updateUV;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.vec3;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.SOUTH;

/**
 * Model core for the fillable slope. The shape part reuses the Copycats+
 * triangular slope assembly (canonical: full height at the south edge,
 * descending to zero at the north edge, rotated by FACING). The cavity is the
 * space above the slope, emitted as a full cube whose bottom face is lowered
 * along the slope with an inverted slope function.
 */
public class FillableSlopeModelCore extends FillableModelCore {

    @Override
    public void emitCopycatQuads(String key, BlockState state, CopycatRenderContext context, BlockState material) {
        int facing = (int) state.getValue(FillableSlopeBlock.FACING).toYRot();
        AssemblyTransform transform = t -> t.rotateY(facing);
        if (FillableCopycatBlock.PART_SHAPE.equals(key)) {
            CopycatSlopeModelCore.assembleSlope(context, transform, 0.0, 16.0, false);
        } else {
            context.assemblePiece(
                    transform,
                    vec3(0, 0, 0),
                    aabb(16, 16, 16),
                    cull(SOUTH),
                    autoCull(),
                    updateUV(slope(Direction.DOWN, (a, b) -> 1.0 - b)));
        }
    }
}
