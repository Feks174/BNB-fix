package dev.feks.allfixmod.combined;

import com.simibubi.create.content.contraptions.StructureTransform;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

/**
 * Fillable column: a square column of the given inset running the full length
 * of the block along the clicked axis (AXIS); the four corners around it are
 * the fillable cavity. Used for the pillar (4px inset, 8px column) and the
 * post (6px inset, 4px column).
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class FillableColumnBlock extends FillableCopycatBlock {

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;

    private final int inset;

    public FillableColumnBlock(Properties properties, int inset) {
        super(properties);
        this.inset = inset;
        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Y));
    }

    public int inset() {
        return inset;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(AXIS));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(AXIS, context.getClickedFace().getAxis());
    }

    @Override
    protected List<int[]> partBoxes(String part, BlockState state) {
        int i = inset;
        boolean cavity = PART_CAVITY.equals(part);
        if (!cavity) {
            return List.of(switch (state.getValue(AXIS)) {
                case X -> new int[]{0, i, i, 16, 16 - i, 16 - i};
                case Z -> new int[]{i, i, 0, 16 - i, 16 - i, 16};
                default -> new int[]{i, 0, i, 16 - i, 16, 16 - i};
            });
        }
        return switch (state.getValue(AXIS)) {
            case X -> List.of(
                    new int[]{0, 0, 0, 16, i, 16},
                    new int[]{0, 16 - i, 0, 16, 16, 16},
                    new int[]{0, i, 0, 16, 16 - i, i},
                    new int[]{0, i, 16 - i, 16, 16 - i, 16});
            case Z -> List.of(
                    new int[]{0, 0, 0, i, 16, 16},
                    new int[]{16 - i, 0, 0, 16, 16, 16},
                    new int[]{i, 0, 0, 16 - i, i, 16},
                    new int[]{i, 16 - i, 0, 16 - i, 16, 16});
            default -> List.of(
                    new int[]{0, 0, 0, 16, 16, i},
                    new int[]{0, 0, 16 - i, 16, 16, 16},
                    new int[]{0, 0, i, i, 16, 16 - i},
                    new int[]{16 - i, 0, i, 16, 16, 16 - i});
        };
    }

    @Override
    protected BlockState transformState(BlockState state, StructureTransform transform) {
        if (transform.rotationAxis == null || transform.rotation == null
                || transform.rotation == net.minecraft.world.level.block.Rotation.NONE) {
            return state;
        }
        Direction.Axis axis = state.getValue(AXIS);
        int steps = transform.rotation.ordinal();
        for (int i = 0; i < steps; i++) {
            axis = rotateAxisAround(axis, transform.rotationAxis);
        }
        return state.setValue(AXIS, axis);
    }

    private static Direction.Axis rotateAxisAround(Direction.Axis axis, Direction.Axis pivot) {
        if (axis == pivot) return axis;
        return switch (pivot) {
            case X -> axis == Direction.Axis.Y ? Direction.Axis.Z : Direction.Axis.Y;
            case Z -> axis == Direction.Axis.X ? Direction.Axis.Y : Direction.Axis.X;
            default -> axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        };
    }
}
