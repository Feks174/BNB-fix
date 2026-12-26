package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import net.minecraft.core.Direction;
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
 * Model core for the fillable column (pillar / post). Canonical geometry
 * (AXIS = Y): column inset..16-inset with four side cavity slabs around it.
 * X and Z axes rotate the canonical column with rotateZ(90) / rotateX(90).
 */
public class FillableColumnModelCore extends FillableModelCore {

    private final int inset;

    public FillableColumnModelCore(int inset) {
        this.inset = inset;
    }

    @Override
    public void emitCopycatQuads(String key, BlockState state, CopycatRenderContext context, BlockState material) {
        AssemblyTransform transform = switch (state.getValue(FillableColumnBlock.AXIS)) {
            case X -> (AssemblyTransform) t -> t.rotateZ(90);
            case Z -> (AssemblyTransform) t -> t.rotateX(90);
            default -> AssemblyTransform.IDENTITY;
        };
        int i = inset;
        int w = 16 - 2 * i;
        if (FillableCopycatBlock.PART_SHAPE.equals(key)) {
            context.assemblePiece(transform, vec3(i, 0, i), aabb(w, 16, w), cull(NORTH | SOUTH | EAST | WEST), autoCull());
        } else {
            context.assemblePiece(transform, vec3(0, 0, 0), aabb(16, 16, i), cull(SOUTH), autoCull());
            context.assemblePiece(transform, vec3(0, 0, 16 - i), aabb(16, 16, i), cull(NORTH), autoCull());
            context.assemblePiece(transform, vec3(0, 0, i), aabb(i, 16, w), cull(EAST | NORTH | SOUTH), autoCull());
            context.assemblePiece(transform, vec3(16 - i, 0, i), aabb(i, 16, w), cull(WEST | NORTH | SOUTH), autoCull());
        }
    }
}
