package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.MaterialItemStorage;
import com.copycatsplus.copycats.foundation.copycat.multistate.WaterloggedMultiStateCopycatBlock;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Abstract "fillable" copycat block, Framed-Blocks style: the block is a full
 * cube tiled by two parts, a decorative shape part ("shape") and a second
 * material part ("cavity") filling the rest of the cube. Each part holds its
 * own material, applied with the regular Copycats+ interactions (right click
 * with a block, offhand auto-fill, wrench removal).
 * <p>
 * Subclasses define their geometry as a list of voxel boxes per part in
 * canonical orientation; the base class derives hit testing, face coverage for
 * culling and appearance from those boxes.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class FillableCopycatBlock extends WaterloggedMultiStateCopycatBlock implements SpecialBlockItemRequirement {

    public static final String PART_SHAPE = "shape";
    public static final String PART_CAVITY = "cavity";

    private static final Set<String> PARTS = new LinkedHashSet<>(List.of(PART_SHAPE, PART_CAVITY));

    private static final VoxelShape FULL = Shapes.block();

    private static volatile BlockState copycatBaseCache;

    private static boolean loggedInteraction;

    protected FillableCopycatBlock(Properties properties) {
        super(properties);
    }

    /**
     * Voxel boxes (min/max in 0..16) of the given part in world orientation
     * for this state. The shape boxes must tile part of the cube and the
     * cavity boxes the exact complement.
     */
    protected abstract List<int[]> partBoxes(String part, BlockState state);

    /**
     * Rotation (quarter turns around Y, following the Copycats assembly
     * rotateY convention) that maps the canonical geometry to this state, or 0
     * for blocks without a horizontal facing.
     */
    protected int yRot(BlockState state) {
        return 0;
    }

    @Override
    public String defaultProperty() {
        return PART_SHAPE;
    }

    @Override
    public Vec3i vectorScale(BlockState state) {
        return new Vec3i(1, 1, 1);
    }

    @Override
    public Vec3i getVectorFromProperty(BlockState state, String property) {
        return Vec3i.ZERO;
    }

    @Override
    public boolean partExists(BlockState state, String property) {
        return PARTS.contains(property);
    }

    @Override
    public Set<String> storageProperties() {
        return PARTS;
    }

    @Override
    public int getColorIndex(String property) {
        return PART_CAVITY.equals(property) ? 1 : 0;
    }

    @Override
    public String getPropertyFromRender(String renderingProperty, BlockState state, BlockGetter level, Vec3i vector, BlockPos blockPos) {
        if (renderingProperty != null && partExists(state, renderingProperty)) return renderingProperty;
        return defaultProperty();
    }

    @Override
    public String getPropertyFromInteraction(BlockState state, BlockGetter level, Vec3i hitLocation, BlockPos blockPos, Direction facing, Vec3 unscaledHit) {
        return inBoxes(partBoxes(PART_SHAPE, state), unscaledHit) ? PART_SHAPE : PART_CAVITY;
    }

    @Override
    public VoxelShape getPartialFaceShape(BlockGetter level, BlockState state, String property, Direction face) {
        if (!partExists(state, property)) return Shapes.empty();
        return faceShape(partBoxes(property, state), face);
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return FULL;
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!loggedInteraction && !stack.isEmpty()) {
            loggedInteraction = true;
            var be = getCopycatBlockEntity(level, pos);
            dev.feks.bntfix.BntFix.LOGGER.info(
                    "[allfixmod] fillable copycat useItemOn: item={}, be={}, side={}, part={}",
                    stack.getItem(), be != null,
                    level.isClientSide() ? "client" : "server",
                    be == null ? "?" : getPropertyFromInteraction(state, level, pos, hitResult, true));
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
        if (isIgnoredConnectivitySide(level, state, side, pos, queryPos, queryState)) {
            return state;
        }
        String part = partForAppearance(state, level, pos, side);
        BlockState material = IMultiStateCopycatBlock.getMaterial(level, pos, part);
        return material.is(Blocks.AIR) ? copycatBaseState() : material;
    }

    private String partForAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side) {
        var be = getCopycatBlockEntity(level, pos);
        boolean shapeCustom = be != null && be.getMaterialItemStorage().hasCustomMaterial(PART_SHAPE);
        boolean cavityCustom = be != null && be.getMaterialItemStorage().hasCustomMaterial(PART_CAVITY);
        if (shapeCustom && !faceShape(partBoxes(PART_SHAPE, state), side).isEmpty()) return PART_SHAPE;
        if (cavityCustom && !faceShape(partBoxes(PART_CAVITY, state), side).isEmpty()) return PART_CAVITY;
        return shapeCustom ? PART_SHAPE : (cavityCustom ? PART_CAVITY : defaultProperty());
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState state, @Nullable BlockEntity blockEntity) {
        return new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, new ItemStack(this));
    }

    @Override
    public BlockState transform(BlockState state, StructureTransform transform) {
        return transformState(state, transform);
    }

    @Override
    public void transformStorage(BlockState state, IMultiStateCopycatBlockEntity be, StructureTransform transform) {
        for (String property : storageProperties()) {
            MaterialItemStorage.MaterialItem item = be.getMaterialItemStorage().getMaterialItem(property);
            BlockState material = item.material();
            BlockState transformed = material;
            if (transform.mirror != null && transform.mirror != Mirror.NONE) {
                transformed = transformed.mirror(transform.mirror);
            }
            if (transform.rotationAxis != null && transform.rotationAxis == Direction.Axis.Y && transform.rotation != Rotation.NONE) {
                transformed = transformed.rotate(transform.rotation);
            }
            if (transformed != material) {
                be.getMaterialItemStorage().storeMaterialItem(property, new MaterialItemStorage.MaterialItem(transformed, item.consumedItem()));
            }
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public Class<com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateCopycatBlockEntity> getBlockEntityClass() {
        return (Class) FillableCopycatBlockEntity.class;
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntityType<? extends com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateCopycatBlockEntity> getBlockEntityType() {
        return CombinedRegistry.FILLABLE_BE_TYPE;
    }

    protected abstract BlockState transformState(BlockState state, StructureTransform transform);

    private static boolean inBoxes(List<int[]> boxes, Vec3 hit) {
        double x = hit.x, y = hit.y, z = hit.z;
        for (int[] b : boxes) {
            if (x >= b[0] / 16.0 && x <= b[3] / 16.0
                    && y >= b[1] / 16.0 && y <= b[4] / 16.0
                    && z >= b[2] / 16.0 && z <= b[5] / 16.0) {
                return true;
            }
        }
        return false;
    }

    protected static VoxelShape boxesShape(List<int[]> boxes) {
        VoxelShape shape = Shapes.empty();
        for (int[] b : boxes) {
            shape = Shapes.or(shape, Block.box(b[0], b[1], b[2], b[3], b[4], b[5]));
        }
        return shape;
    }

    private static VoxelShape faceShape(List<int[]> boxes, Direction face) {
        VoxelShape shape = Shapes.empty();
        for (int[] b : boxes) {
            if (touches(b, face)) {
                shape = Shapes.or(shape, Block.box(b[0], b[1], b[2], b[3], b[4], b[5]));
            }
        }
        return shape;
    }

    private static boolean touches(int[] b, Direction face) {
        return switch (face) {
            case DOWN -> b[1] <= 0;
            case UP -> b[4] >= 16;
            case NORTH -> b[2] <= 0;
            case SOUTH -> b[5] >= 16;
            case WEST -> b[0] <= 0;
            case EAST -> b[3] >= 16;
        };
    }

    protected static BlockState copycatBaseState() {
        BlockState cached = copycatBaseCache;
        if (cached == null) {
            Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("create", "copycat_base"));
            cached = block == null || block.defaultBlockState().isAir()
                    ? Blocks.AIR.defaultBlockState()
                    : block.defaultBlockState();
            copycatBaseCache = cached;
        }
        return cached;
    }

    protected static List<int[]> rotateY(List<int[]> boxes, int quarterTurns) {
        List<int[]> out = new ArrayList<>(boxes.size());
        for (int[] b : boxes) out.add(rotateYBox(b, quarterTurns));
        return out;
    }

    /**
     * Rotates a box by quarter turns around Y following the Copycats assembly
     * rotateY convention: 90 deg maps (x, y, z) to (1 - z, y, x).
     */
    protected static int[] rotateYBox(int[] b, int quarterTurns) {
        int k = ((quarterTurns % 4) + 4) % 4;
        int x1 = b[0], y1 = b[1], z1 = b[2], x2 = b[3], y2 = b[4], z2 = b[5];
        for (int i = 0; i < k; i++) {
            int nx1 = 16 - z2, nz1 = x1, nx2 = 16 - z1, nz2 = x2;
            x1 = nx1; z1 = nz1; x2 = nx2; z2 = nz2;
        }
        return new int[]{x1, y1, z1, x2, y2, z2};
    }

    /**
     * Rotates a horizontal direction the same way as {@link #rotateYBox}.
     */
    protected static Direction rotateYDir(Direction dir, int quarterTurns) {
        int k = ((quarterTurns % 4) + 4) % 4;
        for (int i = 0; i < k; i++) {
            dir = switch (dir) {
                case NORTH -> Direction.EAST;
                case EAST -> Direction.SOUTH;
                case SOUTH -> Direction.WEST;
                case WEST -> Direction.NORTH;
                default -> dir;
            };
        }
        return dir;
    }

    protected static BlockState horizontalTransform(BlockState state, net.minecraft.world.level.block.state.properties.DirectionProperty property, StructureTransform transform) {
        if (transform.mirror != null && transform.mirror != Mirror.NONE) {
            state = state.setValue(property, transform.mirror.mirror(state.getValue(property)));
        }
        if (transform.rotationAxis != null && transform.rotationAxis == Direction.Axis.Y && transform.rotation != Rotation.NONE) {
            state = state.setValue(property, transform.rotateFacing(state.getValue(property)));
        }
        return state;
    }
}
