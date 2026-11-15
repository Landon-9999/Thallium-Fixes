// SPDX-License-Identifier: GPL-3.0-only
package dev.thalliumfixes.core;

import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class ClientFixesConfig {
    private static final Configuration CONFIG = new Configuration(
            new File(Launch.minecraftHome, "config/thalliumfixes/client.cfg"));
    public static boolean biomeIdCache;
    public static boolean cachedBiomesOPlentyFog;
    public static boolean cachedNeatLightingState;
    public static boolean cachedSmoothFontMatrices;
    public static boolean forgeFluidAllocations;
    public static boolean releaseForgeSplashBuffer;
    public static boolean roostTextureReload;
    public static boolean lazyEnderIoJeiRecipes;
    public static boolean lazyThermalJeiRecipes;
    public static boolean lazyForestryJeiRecipes;
    public static boolean indexedJeiTransferGroups;

    static {
        reload();
    }

    private ClientFixesConfig() {
    }

    public static void reload() {
        CONFIG.load();
        biomeIdCache = CONFIG.get("client", "biomeIdCache", true,
                "Cache biome ID lookups. Disable if a mod changes biome registrations during play.").getBoolean();
        cachedBiomesOPlentyFog = CONFIG.get("client", "cachedBiomesOPlentyFog", true,
                "Reuse Biomes O' Plenty fog calculations until position, world, or render distance changes.").getBoolean();
        cachedNeatLightingState = CONFIG.get("client", "cachedNeatLightingState", true,
                "Use Minecraft's cached lighting state for Neat health bars. Disable if health bars leave incorrect lighting.").getBoolean();
        cachedSmoothFontMatrices = CONFIG.get("client", "cachedSmoothFontMatrices", true,
                "Cache Smooth Font's model-view and projection matrix queries until OpenGL state changes.").getBoolean();
        forgeFluidAllocations = CONFIG.get("client", "forgeFluidAllocations", true,
                "Batch Forge fluid state properties and reuse fluid model lookups. Disable if modded fluids render incorrectly.").getBoolean();
        releaseForgeSplashBuffer = CONFIG.get("client", "releaseForgeSplashBuffer", true,
                "Release Forge's loading-screen upload buffer after the splash thread stops.").getBoolean();
        roostTextureReload = CONFIG.get("client", "roostTextureReload", true,
                "Avoid Roost's extra resource reload when custom chicken textures are already stitched.").getBoolean();
        lazyEnderIoJeiRecipes = CONFIG.get("client", "lazyEnderIoJeiRecipes", true,
                "Retain compact Ender IO tank recipe data and create display stacks on demand.").getBoolean();
        lazyThermalJeiRecipes = CONFIG.get("client", "lazyThermalJeiRecipes", true,
                "Retain compact Thermal Expansion transposer alternatives and create display stacks on demand.").getBoolean();
        lazyForestryJeiRecipes = CONFIG.get("client", "lazyForestryJeiRecipes", true,
                "Retain compact Forestry bottler recipe data and create display stacks on demand.").getBoolean();
        indexedJeiTransferGroups = CONFIG.get("client", "indexedJeiTransferGroups", true,
                "Index JEI recipe-transfer alternatives by item and subtype instead of comparing every candidate group.").getBoolean();
        CONFIG.getCategory("client").setRequiresMcRestart(true);
        if (CONFIG.hasChanged()) CONFIG.save();
    }

    public static Configuration configuration() {
        return CONFIG;
    }

    public static boolean allows(String mixin) {
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.biome.")) return biomeIdCache;
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.biomesoplenty.")) return cachedBiomesOPlentyFog;
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.neat.")) return cachedNeatLightingState;
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.smoothfont.")) return cachedSmoothFontMatrices;
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.fluid.")) return forgeFluidAllocations;
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.roost.")) return roostTextureReload;
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.splash.")) return releaseForgeSplashBuffer;
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.jei.enderio.")) return lazyEnderIoJeiRecipes;
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.jei.thermal.")) return lazyThermalJeiRecipes;
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.jei.forestry.")) return lazyForestryJeiRecipes;
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.jei.transfer.")) return indexedJeiTransferGroups;
        throw new IllegalArgumentException("Unknown client mixin " + mixin);
    }
}
