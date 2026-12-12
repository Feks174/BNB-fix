package dev.feks.bntfix.mixin;

import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.Set;

/**
 * Removes Tracks+ recipes (track mounts, suspension tracks, track drive
 * wheels) programmatically, before RecipeManager parses them. Done in code
 * instead of data-pack overrides because the "tracks" mod data pack can
 * load after bntfix and win the same-path override race. The Suspension
 * Key recipe is NOT touched.
 *
 * Runs on both server and client (each side has its own RecipeManager),
 * so the recipes vanish from crafting and from JEI everywhere.
 */
@Mixin(RecipeManager.class)
public class TracksRecipesRemoveMixin {

    @Unique
    private static final Set<String> bntfix$blockedRecipePaths = Set.of(
            "suspension_track",
            "small_suspension_track",
            "large_suspension_track",
            "track_drive_wheel",
            "small_track_drive_wheel",
            "large_track_drive_wheel",
            "track_mount"
    );

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"))
    private void bntfix$removeTracksRecipes(Map<ResourceLocation, JsonElement> jsons, ResourceManager resourceManager,
                                            ProfilerFiller profiler, CallbackInfo ci) {
        jsons.keySet().removeIf(key ->
                "tracks".equals(key.getNamespace()) && bntfix$blockedRecipePaths.contains(key.getPath()));
    }
}
