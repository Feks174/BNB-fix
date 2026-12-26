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
 * Fillable panel: a 2-pixel plate against the clicked face (FACING, all six
 * directions); the rest of the cube is the fillable cavity.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class FillablePanelBlock extends FillableCopycatBlock {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public FillablePanelBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(FACING, context.getClickedFace());
    }

    @Override
    protected List<int[]> partBoxes(String part, BlockState state) {
        Direction facing = state.getValue(FACING);
        boolean cavity = PART_CAVITY.equals(part);
        return switch (facing) {
            case DOWN -> List.of(cavity ? new int[]{0, 2, 0, 16, 16, 16} : new int[]{0, 0, 0, 16, 2, 16});
            case UP -> List.of(cavity ? new int[]{0, 0, 0, 16, 14, 16} : new int[]{0, 14, 0, 16, 16, 16});
            default -> {
                int k = switch (facing) {
                    case EAST -> 1;
                    case SOUTH -> 2;
                    case WEST -> 3;
                    default -> 0;
                };
                yield rotateY(List.of(cavity ? new int[]{0, 0, 2, 16, 16, 16} : new int[]{0, 0, 0, 16, 16, 2}), k);
            }
        };
    }

    @Override
    protected BlockState transformState(BlockState state, StructureTransform transform) {
        Direction facing = state.getValue(FACING);
        if (transform.mirror != null && transform.mirror != net.minecraft.world.level.block.Mirror.NONE
                && facing.getAxis().isHorizontal()) {
            state = state.setValue(FACING, transform.mirror.mirror(facing));
        }
        if (transform.rotationAxis == null || transform.rotation == net.minecraft.world.level.block.Rotation.NONE) {
            return state;
        }
        if (transform.rotationAxis == Direction.Axis.Y) {
            if (facing.getAxis().isHorizontal()) {
                state = state.setValue(FACING, transform.rotateFacing(facing));
            }
            return state;
        }
        int steps = transform.rotation.ordinal();
        Direction rotated = facing;
        for (int i = 0; i < steps; i++) {
            rotated = rotateAroundAxis(rotated, transform.rotationAxis);
        }
        return state.setValue(FACING, rotated);
    }

    private static Direction rotateAroundAxis(Direction dir, Direction.Axis axis) {
        if (axis == Direction.Axis.X) {
            return switch (dir) {
                case NORTH -> Direction.DOWN;
                case DOWN -> Direction.SOUTH;
                case SOUTH -> Direction.UP;
                case UP -> Direction.NORTH;
                default -> dir;
            };
        }
        if (axis == Direction.Axis.Z) {
            return switch (dir) {
                case NORTH -> Direction.UP;
                case UP -> Direction.SOUTH;
                case SOUTH -> Direction.DOWN;
                case DOWN -> Direction.NORTH;
                default -> dir;
            };
        }
        return dir;
    }
}
