package dev.feks.allfixmod.combined;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Registration for the combined copycat block, on the allfixmod mod event bus.
 * Only loaded when Copycats+ is present (guarded by CombinedRegistryGate), since
 * the block class extends Copycats+ classes.
 */
@EventBusSubscriber(modid = "allfixmod", bus = EventBusSubscriber.Bus.MOD)
public final class CombinedRegistry {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("allfixmod", "copycat_stairs_slab");

    public static CopycatStairsSlabBlock BLOCK;
    public static BlockItem ITEM;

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
    }

    public static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        ResourceLocation tab = event.getTabKey().location();
        if (tab.equals(CreativeModeTabs.BUILDING_BLOCKS.location())
                || (tab.getNamespace().equals("create") && tab.getPath().contains("building"))) {
            event.accept(ITEM);
        }
    }
}
