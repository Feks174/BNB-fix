package dev.feks.allfixmod.combined;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

/**
 * Registration for the combined and fillable copycat blocks. Invoked from
 * {@link CombinedRegistryGate} (which holds the actual event subscriptions) so
 * this class is only loaded when Copycats+ is present, since the block classes
 * extend Copycats+ classes.
 */
public final class CombinedRegistry {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("allfixmod", "copycat_stairs_slab");
    public static final ResourceLocation BE_ID = ResourceLocation.fromNamespaceAndPath("allfixmod", "copycat_stairs_slab_be");

    public static final ResourceLocation FILLABLE_BE_ID = ResourceLocation.fromNamespaceAndPath("allfixmod", "fillable_copycat_be");

    public static CopycatStairsSlabBlock BLOCK;
    public static BlockItem ITEM;
    public static BlockEntityType<StairsSlabCopycatBlockEntity> BLOCK_ENTITY_TYPE;

    public static FillableVerticalStairsBlock FILLABLE_VERTICAL_STAIRS;
    public static FillableSlopeBlock FILLABLE_SLOPE;
    public static FillablePanelBlock FILLABLE_PANEL;
    public static FillablePillarBlock FILLABLE_PILLAR;
    public static FillablePostBlock FILLABLE_POST;
    public static FillableCornerBlock FILLABLE_CORNER;

    public static BlockItem FILLABLE_VERTICAL_STAIRS_ITEM;
    public static BlockItem FILLABLE_SLOPE_ITEM;
    public static BlockItem FILLABLE_PANEL_ITEM;
    public static BlockItem FILLABLE_PILLAR_ITEM;
    public static BlockItem FILLABLE_POST_ITEM;
    public static BlockItem FILLABLE_CORNER_ITEM;

    public static BlockEntityType<FillableCopycatBlockEntity> FILLABLE_BE_TYPE;

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("allfixmod", path);
    }

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(1.0f, 6.0f)
                .sound(SoundType.WOOD)
                .noOcclusion();
    }

    private CombinedRegistry() {}

    public static void registerBlocks(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> {
            BLOCK = new CopycatStairsSlabBlock(properties());
            helper.register(ID, BLOCK);

            FILLABLE_VERTICAL_STAIRS = new FillableVerticalStairsBlock(properties());
            helper.register(id("fillable_vertical_stairs"), FILLABLE_VERTICAL_STAIRS);
            FILLABLE_SLOPE = new FillableSlopeBlock(properties());
            helper.register(id("fillable_slope"), FILLABLE_SLOPE);
            FILLABLE_PANEL = new FillablePanelBlock(properties());
            helper.register(id("fillable_panel"), FILLABLE_PANEL);
            FILLABLE_PILLAR = new FillablePillarBlock(properties());
            helper.register(id("fillable_pillar"), FILLABLE_PILLAR);
            FILLABLE_POST = new FillablePostBlock(properties());
            helper.register(id("fillable_post"), FILLABLE_POST);
            FILLABLE_CORNER = new FillableCornerBlock(properties());
            helper.register(id("fillable_corner"), FILLABLE_CORNER);
        });
        event.register(Registries.ITEM, helper -> {
            ITEM = new BlockItem(BLOCK, new Item.Properties());
            helper.register(ID, ITEM);

            FILLABLE_VERTICAL_STAIRS_ITEM = new BlockItem(FILLABLE_VERTICAL_STAIRS, new Item.Properties());
            helper.register(id("fillable_vertical_stairs"), FILLABLE_VERTICAL_STAIRS_ITEM);
            FILLABLE_SLOPE_ITEM = new BlockItem(FILLABLE_SLOPE, new Item.Properties());
            helper.register(id("fillable_slope"), FILLABLE_SLOPE_ITEM);
            FILLABLE_PANEL_ITEM = new BlockItem(FILLABLE_PANEL, new Item.Properties());
            helper.register(id("fillable_panel"), FILLABLE_PANEL_ITEM);
            FILLABLE_PILLAR_ITEM = new BlockItem(FILLABLE_PILLAR, new Item.Properties());
            helper.register(id("fillable_pillar"), FILLABLE_PILLAR_ITEM);
            FILLABLE_POST_ITEM = new BlockItem(FILLABLE_POST, new Item.Properties());
            helper.register(id("fillable_post"), FILLABLE_POST_ITEM);
            FILLABLE_CORNER_ITEM = new BlockItem(FILLABLE_CORNER, new Item.Properties());
            helper.register(id("fillable_corner"), FILLABLE_CORNER_ITEM);
        });
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> {
            BLOCK_ENTITY_TYPE = BlockEntityType.Builder.of(
                    (pos, state) -> new StairsSlabCopycatBlockEntity(BLOCK_ENTITY_TYPE, pos, state),
                    BLOCK).build(null);
            helper.register(BE_ID, BLOCK_ENTITY_TYPE);

            FILLABLE_BE_TYPE = BlockEntityType.Builder.of(
                    (pos, state) -> new FillableCopycatBlockEntity(FILLABLE_BE_TYPE, pos, state),
                    FILLABLE_VERTICAL_STAIRS, FILLABLE_SLOPE, FILLABLE_PANEL,
                    FILLABLE_PILLAR, FILLABLE_POST, FILLABLE_CORNER).build(null);
            helper.register(FILLABLE_BE_ID, FILLABLE_BE_TYPE);
        });
    }

    public static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        ResourceLocation tab = event.getTabKey().location();
        if (tab.equals(CreativeModeTabs.BUILDING_BLOCKS.location())
                || (tab.getNamespace().equals("create") && tab.getPath().contains("building"))) {
            event.accept(ITEM);
            for (BlockItem item : List.of(FILLABLE_VERTICAL_STAIRS_ITEM, FILLABLE_SLOPE_ITEM, FILLABLE_PANEL_ITEM,
                    FILLABLE_PILLAR_ITEM, FILLABLE_POST_ITEM, FILLABLE_CORNER_ITEM)) {
                event.accept(item);
            }
        }
    }
}
