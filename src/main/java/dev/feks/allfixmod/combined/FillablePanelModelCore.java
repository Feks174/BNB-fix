package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.aabb;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.autoCull;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.cull;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.vec3;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.NORTH;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.SOUTH;

/**
 * Model core for the fillable panel. Canonical geometry: 2px plate at the
 * north face; FACING (all six directions) rotates it via rotateY for
 * horizontal directions and rotateX for up/down.
 */
public class FillablePanelModelCore extends FillableModelCore {

    @Override
    public void emitCopycatQuads(String key, BlockState state, CopycatRenderContext context, BlockState material) {
        AssemblyTransform transform = switch (state.getValue(FillablePanelBlock.FACING)) {
            case SOUTH -> (AssemblyTransform) t -> t.rotateY(180);
            case EAST -> (AssemblyTransform) t -> t.rotateY(90);
            case WEST -> (AssemblyTransform) t -> t.rotateY(270);
            case DOWN -> (AssemblyTransform) t -> t.rotateX(90);
            case UP -> (AssemblyTransform) t -> t.rotateX(270);
            default -> AssemblyTransform.IDENTITY;
        };
        if (FillableCopycatBlock.PART_SHAPE.equals(key)) {
            context.assemblePiece(transform, vec3(0, 0, 0), aabb(16, 16, 2), cull(SOUTH), autoCull());
        } else {
            context.assemblePiece(transform, vec3(0, 0, 2), aabb(16, 16, 14), cull(NORTH), autoCull());
        }
    }
}
