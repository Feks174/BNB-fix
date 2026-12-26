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

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

/**
 * Fillable slope: a full-block ramp rising toward the FACING side, with the
 * space above the slope as the fillable cavity.
 * <p>
 * Canonical geometry (FACING = NORTH): the ramp surface rises from height 0 at
 * the south edge to a full block at the north edge; approximated by four
 * 4-pixel steps for voxel shapes.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class FillableSlopeBlock extends FillableCopycatBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final List<int[]> CANONICAL_SHAPE = List.of(
            new int[]{0, 0, 0, 16, 4, 4},
            new int[]{0, 0, 4, 16, 8, 8},
            new int[]{0, 0, 8, 16, 12, 12},
            new int[]{0, 0, 12, 16, 16, 16});
    private static final List<int[]> CANONICAL_CAVITY = List.of(
            new int[]{0, 4, 0, 16, 16, 4},
            new int[]{0, 8, 4, 16, 16, 8},
            new int[]{0, 12, 8, 16, 16, 12});

    public FillableSlopeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected int yRot(BlockState state) {
        return (int) state.getValue(FACING).toYRot() / 90;
    }

    @Override
    protected List<int[]> partBoxes(String part, BlockState state) {
        int k = yRot(state);
        return PART_CAVITY.equals(part) ? rotateY(CANONICAL_CAVITY, k) : rotateY(CANONICAL_SHAPE, k);
    }

    @Override
    protected BlockState transformState(BlockState state, StructureTransform transform) {
        return horizontalTransform(state, FACING, transform);
    }
}
