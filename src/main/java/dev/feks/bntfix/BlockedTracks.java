package dev.feks.bntfix;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Tracks+ items locked down by bntfix: no crafting, red-square icon.
 *
 * Perf note: isBlockedItem() is called from ItemRenderer#getModel for EVERY
 * rendered item EVERY frame (BlockedItemIconMixin). Resolving the blocked
 * items once into an identity-keyed set turns the per-frame check into a
 * single O(1) hash lookup with no ResourceLocation map access and no string
 * comparisons on the hot path.
 */
public final class BlockedTracks {

    public static final String NAMESPACE = "tracks";

    public static final Set<String> PATHS = Set.of(
            "suspension_track",
            "small_suspension_track",
            "large_suspension_track",
            "track_drive_wheel",
            "small_track_drive_wheel",
            "large_track_drive_wheel",
            "track_mount"
    );

    private static volatile Set<Item> blockedItems;

    public static boolean isBlockedItem(Item item) {
        Set<Item> set = blockedItems;
        if (set == null) {
            set = resolve();
            blockedItems = set;
        }
        return set.contains(item);
    }

    private static Set<Item> resolve() {
        Set<Item> set = Collections.newSetFromMap(new IdentityHashMap<>());
        for (var entry : BuiltInRegistries.ITEM.entrySet()) {
            ResourceLocation id = entry.getKey().location();
            if (NAMESPACE.equals(id.getNamespace()) && PATHS.contains(id.getPath())) {
                set.add(entry.getValue());
            }
        }
        return set;
    }

    private BlockedTracks() {
    }
}
