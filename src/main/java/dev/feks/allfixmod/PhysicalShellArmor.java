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
 *  - HEAVY ("hardsteel" / "hard_steel" / "nickel" in the path): a cannon-fired
 *    shell cannot penetrate it, but its fuze still detonates on the surface
 *    and the blast follows normal shell rules. A physicalized shell therefore
 *    detonates against it only on a hard (cannon-like) impact.
 *  - COMPOSITE ("copmosite" - SAB 1.4.3 real id s_a_b:copmositearmor, typo in
 *    SAB itself - or "composite", plus createbigcannons:nethersteel_block and
 *    minecraft:netherite_block): immune to shell blasts (cbccontraptiondamage
 *    protects it in ExplosionEvent.Detonate), so a physicalized shell never
 *    detonates against it.
 *  - everything else (plain SAB steel armor, non-armor blocks) is NOT
 *    protected: the vanilla detonation runs, exactly like a shell fired from
 *    a cannon.
 *
 * Self-contained on purpose: this mod must compile and run even when the
 * cbccontraptiondamage classes are not in the same jar (the bnt-unified subset).
 * The result only depends on Block, cached in a ConcurrentHashMap.
 */
public final class PhysicalShellArmor {

    public static final int TIER_NONE = 0;
    public static final int TIER_HEAVY = 1;
    public static final int TIER_COMPOSITE = 2;

    /** A physicalized shell detonates on heavy armor only above this impact velocity (blocks/s). */
    public static final double HEAVY_DETONATE_VELOCITY = 8.0;

    private static final Map<Block, Integer> TIER_CACHE = new ConcurrentHashMap<>();

    private PhysicalShellArmor() {}

    public static int tier(BlockState state) {
        if (state == null || state.isAir()) return TIER_NONE;
        return TIER_CACHE.computeIfAbsent(state.getBlock(), PhysicalShellArmor::classify);
    }

    public static boolean isHeavy(BlockState state) {
        return tier(state) == TIER_HEAVY;
    }

    public static boolean isComposite(BlockState state) {
        return tier(state) == TIER_COMPOSITE;
    }

    public static boolean isProtected(BlockState state) {
        return tier(state) != TIER_NONE;
    }

    private static int classify(Block block) {
        ResourceLocation loc = BuiltInRegistries.BLOCK.getKey(block);
        if (loc == null) return TIER_NONE;
        String ns = loc.getNamespace();
        String path = loc.getPath();
        boolean sab = ns.equals("sab") || ns.equals("s_a_b");
        if (!sab && !path.contains("steel") && !path.contains("netherite")) return TIER_NONE;
        if (path.contains("copmosite") || path.contains("composite")) return TIER_COMPOSITE;
        if (ns.equals("createbigcannons") && path.equals("nethersteel_block")) return TIER_COMPOSITE;
        if (ns.equals("minecraft") && path.equals("netherite_block")) return TIER_COMPOSITE;
        if (path.contains("hardsteel") || path.contains("hard_steel") || path.contains("nickel")) return TIER_HEAVY;
        return TIER_NONE;
    }
}
