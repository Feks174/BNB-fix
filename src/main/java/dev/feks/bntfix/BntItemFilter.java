package dev.feks.bntfix;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * All Tracks+ (modid "tracks") items/blocks except the Suspension Key
 * are considered "blocked": their recipes are removed (data overrides),
 * they are hidden from the creative tabs and from JEI, so in survival
 * only the suspension key is obtainable. Bits 'n' Tracks itself is not
 * touched.
 */
public final class BntItemFilter {

    private static final String TARGET_MODID = "tracks";
    private static final String KEEP = "suspension_key";

    private static volatile Set<Item> blockedCache;

    private BntItemFilter() {
    }

    public static boolean isBlocked(ItemStack stack) {
        return stack != null && !stack.isEmpty() && isBlocked(stack.getItem());
    }

    public static boolean isBlocked(Item item) {
        return getBlocked().contains(item);
    }

    public static List<ItemStack> blockedStacks() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Item item : getBlocked()) {
            stacks.add(new ItemStack(item));
        }
        return stacks;
    }

    private static Set<Item> getBlocked() {
        Set<Item> set = blockedCache;
        if (set == null) {
            set = new HashSet<>();
            for (Item item : BuiltInRegistries.ITEM) {
                ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
                if (TARGET_MODID.equals(key.getNamespace()) && !KEEP.equals(key.getPath())) {
                    set.add(item);
                }
            }
            blockedCache = set;
        }
        return set;
    }
}
