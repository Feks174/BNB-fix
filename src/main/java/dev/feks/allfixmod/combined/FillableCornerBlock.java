package dev.feks.allfixmod.combined;

import com.simibubi.create.content.contraptions.StructureTransform;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

/**
 * Fillable corner: an 8x8x8 octant cube; FACING selects the horizontal side
 * the corner sits on (with the perpendicular half being the clockwise
 * neighbour), HALF selects bottom or top. The rest of the cube is the
 * fillable cavity.
 * <p>
 * Canonical geometry (FACING = SOUTH, HALF = bottom): octant x 0..8, y 0..8,
 * z 8..16.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class FillableCornerBlock extends FillableCopycatBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;

    public FillableCornerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.SOUTH).setValue(HALF, Half.BOTTOM));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, HALF));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Half half = context.getClickLocation().y - context.getClickedPos().getY() > 0.5 ? Half.TOP : Half.BOTTOM;
        return super.getStateForPlacement(context).setValue(FACING, context.getHorizontalDirection()).setValue(HALF, half);
    }

    @Override
    protected int yRot(BlockState state) {
        return (int) state.getValue(FACING).toYRot() / 90;
    }

    @Override
    protected List<int[]> partBoxes(String part, BlockState state) {
        int k = yRot(state);
        List<int[]> canonical;
        if (PART_CAVITY.equals(part)) {
            canonical = List.of(
                    new int[]{0, 8, 0, 16, 16, 16},
                    new int[]{0, 0, 0, 16, 8, 8},
                    new int[]{8, 0, 8, 16, 8, 16});
        } else {
            canonical = List.of(new int[]{0, 0, 8, 8, 8, 16});
        }
        List<int[]> rotated = rotateY(canonical, k);
        if (state.getValue(HALF) == Half.TOP) {
            rotated = rotated.stream().map(b -> new int[]{b[0], 16 - b[4], b[2], b[3], 16 - b[1], b[5]}).toList();
        }
        return rotated;
    }

    @Override
    protected BlockState transformState(BlockState state, StructureTransform transform) {
        return horizontalTransform(state, FACING, transform);
    }
}
