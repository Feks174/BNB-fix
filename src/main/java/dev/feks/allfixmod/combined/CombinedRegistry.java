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

/**
 * Registration for the combined copycat block. Invoked from
 * {@link CombinedRegistryGate} (which holds the actual event subscriptions) so
 * this class is only loaded when Copycats+ is present, since the block class
 * extends Copycats+ classes.
 */
public final class CombinedRegistry {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("allfixmod", "copycat_stairs_slab");
    public static final ResourceLocation BE_ID = ResourceLocation.fromNamespaceAndPath("allfixmod", "copycat_stairs_slab_be");

    public static CopycatStairsSlabBlock BLOCK;
    public static BlockItem ITEM;
    public static BlockEntityType<StairsSlabCopycatBlockEntity> BLOCK_ENTITY_TYPE;

    private CombinedRegistry() {}

    public static void registerBlocks(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> {
            BLOCK = new CopycatStairsSlabBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(1.0f, 6.0f)
                    .sound(SoundType.WOOD)
                    .noOcclusion());
            helper.register(ID, BLOCK);
        });
        event.register(Registries.ITEM, helper -> {
            ITEM = new BlockItem(BLOCK, new Item.Properties());
            helper.register(ID, ITEM);
        });
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> {
            BLOCK_ENTITY_TYPE = BlockEntityType.Builder.of(
                    (pos, state) -> new StairsSlabCopycatBlockEntity(BLOCK_ENTITY_TYPE, pos, state),
                    BLOCK).build(null);
            helper.register(BE_ID, BLOCK_ENTITY_TYPE);
        });
    }

    public static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        ResourceLocation tab = event.getTabKey().location();
        if (tab.equals(CreativeModeTabs.BUILDING_BLOCKS.location())
                || (tab.getNamespace().equals("create") && tab.getPath().contains("building"))) {
            event.accept(ITEM);
        }
    }
}
