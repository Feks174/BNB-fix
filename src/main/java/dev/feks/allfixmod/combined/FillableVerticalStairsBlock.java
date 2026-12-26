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
 * Fillable vertical stairs: a straight stair mounted on a wall. The wall slab
 * sits on the FACING side, the step rises sideways on the clockwise half of
 * the open side; the cavity fills the remaining quarter.
 * <p>
 * Canonical geometry (FACING = NORTH): wall z 0..8 (full x), step x 8..16,
 * z 8..16, cavity x 0..8, z 8..16.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class FillableVerticalStairsBlock extends FillableCopycatBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final List<int[]> CANONICAL_SHAPE = List.of(
            new int[]{0, 0, 0, 16, 16, 8},
            new int[]{8, 0, 8, 16, 16, 16});
    private static final List<int[]> CANONICAL_CAVITY = List.of(
            new int[]{0, 0, 8, 8, 16, 16});

    public FillableVerticalStairsBlock(Properties properties) {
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
        return (((int) state.getValue(FACING).toYRot() + 180) % 360) / 90;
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
