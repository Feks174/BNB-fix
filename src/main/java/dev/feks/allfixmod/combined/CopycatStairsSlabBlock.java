package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.MaterialItemStorage;
import com.copycatsplus.copycats.foundation.copycat.multistate.WaterloggedMultiStateCopycatBlock;
import com.google.common.collect.ImmutableMap;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A combined multi-state copycat block: a bottom-half stair plus a top slab that
 * fills the remaining cavity, forming a seamless full cube. Each part is filled
 * with its own material, like Framed blocks.
 *
 * Geometry (local voxels, FACING = the side the stair step is on):
 *  - "stairs" part: bottom slab (y 0..8, full footprint) + step (y 8..16 on the FACING half)
 *  - "slab" part:   top slab (y 8..16 on the half opposite to FACING)
 *
 * Extends the Copycats+ multi-state framework, so materials are applied with the
 * same interactions (right-click with a block, offhand auto-fill, wrench removal,
 * CT toggle) and the block works on contraptions, trains, Sable physics objects
 * and in the plain world via StructureTransform support.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CopycatStairsSlabBlock extends WaterloggedMultiStateCopycatBlock implements SpecialBlockItemRequirement {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final String PART_STAIRS = "stairs";
    public static final String PART_SLAB = "slab";

    private static final Set<String> PARTS = new LinkedHashSet<>(java.util.List.of(PART_SLAB, PART_STAIRS));

    private static final VoxelShape FULL = Shapes.block();
    private static final VoxelShape BOTTOM_HALF = Block.box(0, 0, 0, 16, 8, 16);

    private record FaceData(String property, Direction facing, Direction face) {
    }

    private final ImmutableMap<FaceData, VoxelShape> partialFaceCache;

    public CopycatStairsSlabBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
        ImmutableMap.Builder<FaceData, VoxelShape> builder = ImmutableMap.builder();
        for (String property : storageProperties()) {
            for (Direction facing : FACING.getPossibleValues()) {
                for (Direction face : Direction.values()) {
                    builder.put(new FaceData(property, facing, face), computePartialFace(property, facing, face));
                }
            }
        }
        this.partialFaceCache = builder.build();
    }

    @Override
    public String defaultProperty() {
        return PART_STAIRS;
    }

    @Override
    public Vec3i vectorScale(BlockState state) {
        return new Vec3i(1, 1, 1);
    }

    @Override
    public String getPropertyFromInteraction(BlockState state, BlockGetter level, Vec3i hitLocation, BlockPos blockPos, Direction facing, Vec3 unscaledHit) {
        Direction step = state.getValue(FACING);
        if (unscaledHit.y < 0.5) return PART_STAIRS;
        double along = step.getAxis() == Direction.Axis.X ? unscaledHit.x : unscaledHit.z;
        boolean onStepSide = step.getAxisDirection() == Direction.AxisDirection.POSITIVE ? along >= 0.5 : along < 0.5;
        return onStepSide ? PART_STAIRS : PART_SLAB;
    }

    @Override
    public String getPropertyFromRender(String renderingProperty, BlockState state, BlockGetter level, Vec3i vector, BlockPos blockPos) {
        if (renderingProperty != null && partExists(state, renderingProperty)) return renderingProperty;
        return defaultProperty();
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
        return PART_SLAB.equals(property) ? 1 : 0;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return FULL;
    }

    @Override
    public VoxelShape getPartialFaceShape(BlockGetter level, BlockState state, String property, Direction face) {
        if (!partExists(state, property)) return Shapes.empty();
        return partialFaceCache.getOrDefault(new FaceData(property, state.getValue(FACING), face), Shapes.empty());
    }

    @Override
    public BlockState transform(BlockState state, StructureTransform transform) {
        if (transform.mirror != null && transform.mirror != net.minecraft.world.level.block.Mirror.NONE) {
            state = state.setValue(FACING, transform.mirror.mirror(state.getValue(FACING)));
        }
        if (transform.rotationAxis != null && transform.rotationAxis == Direction.Axis.Y && transform.rotation != net.minecraft.world.level.block.Rotation.NONE) {
            state = state.setValue(FACING, transform.rotateFacing(state.getValue(FACING)));
        }
        return state;
    }

    @Override
    public void transformStorage(BlockState state, com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity be, StructureTransform transform) {
        for (String property : storageProperties()) {
            MaterialItemStorage.MaterialItem item = be.getMaterialItemStorage().getMaterialItem(property);
            BlockState material = item.material();
            BlockState transformed = material;
            if (transform.mirror != null && transform.mirror != net.minecraft.world.level.block.Mirror.NONE) {
                transformed = transformed.mirror(transform.mirror);
            }
            if (transform.rotationAxis != null && transform.rotationAxis == Direction.Axis.Y && transform.rotation != net.minecraft.world.level.block.Rotation.NONE) {
                transformed = transformed.rotate(transform.rotation);
            }
            if (transformed != material) {
                be.getMaterialItemStorage().storeMaterialItem(property, new MaterialItemStorage.MaterialItem(transformed, item.consumedItem()));
            }
        }
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState state, @Nullable net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
        return new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, new ItemStack(this));
    }

    @Override
    public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
        if (isIgnoredConnectivitySide(level, state, side, pos, queryPos, queryState)) {
            return state;
        }
        BlockState material = IMultiStateCopycatBlock.getMaterial(level, pos, propertyForAppearance(state, level, pos, side));
        return material.is(Blocks.AIR) ? copycatBaseState() : material;
    }

    private static volatile BlockState copycatBaseCache;

    private static BlockState copycatBaseState() {
        BlockState cached = copycatBaseCache;
        if (cached == null) {
            Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("create", "copycat_base"));
            cached = block == null ? Blocks.AIR.defaultBlockState() : block.defaultBlockState();
            copycatBaseCache = cached;
        }
        return cached;
    }

    private String propertyForAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side) {
        Direction facing = state.getValue(FACING);
        if (side == Direction.DOWN || side == facing) return PART_STAIRS;
        if (side == Direction.UP || side == facing.getOpposite()
                || side.getAxis() != facing.getAxis()) {
            var be = getCopycatBlockEntity(level, pos);
            boolean stairsCustom = be != null && be.getMaterialItemStorage().hasCustomMaterial(PART_STAIRS);
            boolean slabCustom = be != null && be.getMaterialItemStorage().hasCustomMaterial(PART_SLAB);
            if (stairsCustom) return PART_STAIRS;
            if (slabCustom) return PART_SLAB;
        }
        return defaultProperty();
    }

    @Override
    public net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hitResult) {
        if (!loggedInteraction && !stack.isEmpty()) {
            loggedInteraction = true;
            var be = getCopycatBlockEntity(level, pos);
            dev.feks.bntfix.BntFix.LOGGER.info(
                    "[allfixmod] combined copycat useItemOn: item={}, be={}, part={}, side={}",
                    stack.getItem(), be != null,
                    be == null ? "?" : getPropertyFromInteraction(state, level, pos, hitResult, true),
                    level.isClientSide() ? "client" : "server");
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    private static boolean loggedInteraction;

    @SuppressWarnings("unchecked")
    @Override
    public Class<com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateCopycatBlockEntity> getBlockEntityClass() {
        return (Class) StairsSlabCopycatBlockEntity.class;
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntityType<? extends com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateCopycatBlockEntity> getBlockEntityType() {
        return CombinedRegistry.BLOCK_ENTITY_TYPE;
    }

    private static VoxelShape computePartialFace(String property, Direction facing, Direction face) {
        if (PART_STAIRS.equals(property)) {
            if (face == facing) return FULL;
            if (face == Direction.DOWN) return FULL;
            if (face == Direction.UP) return stepShape(facing);
            if (face == facing.getOpposite()) return BOTTOM_HALF;
            return FULL;
        }
        if (face == Direction.UP) return FULL;
        if (face == Direction.DOWN || face == facing) return Shapes.empty();
        return slabSideShape(facing);
    }

    private static VoxelShape stepShape(Direction facing) {
        return switch (facing) {
            case NORTH -> Block.box(0, 8, 0, 16, 16, 8);
            case SOUTH -> Block.box(0, 8, 8, 16, 16, 16);
            case WEST -> Block.box(0, 8, 0, 8, 16, 16);
            case EAST -> Block.box(8, 8, 0, 16, 16, 16);
            default -> Shapes.empty();
        };
    }

    private static VoxelShape slabSideShape(Direction facing) {
        return switch (facing) {
            case NORTH -> Block.box(0, 8, 8, 16, 16, 16);
            case SOUTH -> Block.box(0, 8, 0, 16, 16, 8);
            case WEST -> Block.box(8, 8, 0, 16, 16, 16);
            case EAST -> Block.box(0, 8, 0, 8, 16, 16);
            default -> Shapes.empty();
        };
    }
}
