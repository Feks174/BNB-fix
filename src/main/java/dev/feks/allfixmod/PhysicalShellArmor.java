package dev.feks.allfixmod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Classification of SAB armor blocks for physicalized (physics-object) shells,
 * mirroring the tier rules of cbccontraptiondamage (ArmorTiers, cbc-explosive-plus):
 *
 *  - PROTECTED (a cannon-fired shell cannot penetrate, so a physicalized shell
 *    must not detonate against it either):
 *      HEAVY    - "hardsteel" / "hard_steel" / "nickel" in the path;
 *      COMPOSITE - "copmosite" (SAB 1.4.3 real id s_a_b:copmositearmor, typo in
 *      SAB itself) or "composite", plus createbigcannons:nethersteel_block and
 *      minecraft:netherite_block;
 *  - everything else (plain SAB steel armor, non-armor blocks) is NOT protected:
 *    the vanilla detonation runs, exactly like a shell fired from a cannon.
 *
 * Self-contained on purpose: this mod must compile and run even when the
 * cbccontraptiondamage classes are not in the same jar (the bnt-unified subset).
 * The result only depends on Block, cached in a ConcurrentHashMap.
 */
public final class PhysicalShellArmor {

    private static final Map<Block, Boolean> PROTECTED_CACHE = new ConcurrentHashMap<>();

    private PhysicalShellArmor() {}

    public static boolean isProtected(BlockState state) {
        if (state == null || state.isAir()) return false;
        return PROTECTED_CACHE.computeIfAbsent(state.getBlock(), PhysicalShellArmor::classify);
    }

    private static boolean classify(Block block) {
        ResourceLocation loc = BuiltInRegistries.BLOCK.getKey(block);
        if (loc == null) return false;
        String ns = loc.getNamespace();
        String path = loc.getPath();
        boolean sab = ns.equals("sab") || ns.equals("s_a_b");
        if (!sab && !path.contains("steel") && !path.contains("netherite")) return false;
        if (path.contains("copmosite") || path.contains("composite")) return true;
        if (ns.equals("createbigcannons") && path.equals("nethersteel_block")) return true;
        if (ns.equals("minecraft") && path.equals("netherite_block")) return true;
        if (path.contains("hardsteel") || path.contains("hard_steel") || path.contains("nickel")) return true;
        return false;
    }
}
