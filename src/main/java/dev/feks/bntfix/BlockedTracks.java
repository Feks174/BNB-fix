package dev.feks.bntfix;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.Set;

/**
 * Tracks+ items locked down by bntfix: no crafting, red-square icon.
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

    public static boolean isBlockedItem(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return NAMESPACE.equals(id.getNamespace()) && PATHS.contains(id.getPath());
    }

    private BlockedTracks() {
    }
}
