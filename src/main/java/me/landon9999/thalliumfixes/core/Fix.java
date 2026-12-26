package me.landon9999.thalliumfixes.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

public enum Fix {
    BIOME_ID_CACHE("memory", "client", false, "client.biome", "biomeIdCache",
            "Cache biome ID lookups. Disable if a mod changes biome registrations during play."),
    FORGE_FLUID_ALLOCATIONS("memory", "client", false, "client.fluid", "forgeFluidAllocations",
            "Batch Forge fluid state properties and reuse fluid model lookups. Disable if modded fluids render incorrectly."),
    RELEASE_FORGE_SPLASH_BUFFER("memory", "client", false, "client.splash", "releaseForgeSplashBuffer",
            "Release Forge's loading-screen upload buffer after the splash thread stops."),
    WRAP_LOADING_TIPS("compatibility", "client", false, "client.loadingtips", "wrapLoadingTips",
            "Wrap long centered Custom Loading Screen tips above their original baseline. Requires a restart."),
    DEDUPLICATE_ANIMATION_FRAMES("memory", "client", false, "client.texture", "deduplicateAnimationFrames",
            "Share identical pixels in animated textures after stitching. Disable if animations display incorrectly."),
    FAST_RESOURCE_PACK_MENU("memory", "client", false, "client.resourcepacks", "fastResourcePackMenu",
            "Reuse resource pack icons and text layouts and draw only visible rows. Requires a restart."),
    LIMIT_TEXTURE_RESOLUTION("memory", "client", false, "client.resolution", "limitTextureResolution",
            "Reduce oversized item and block textures to 32x32 per frame. May soften high-resolution textures. Requires a restart."),
    SAFE_INTEGRATED_SERVER_SHUTDOWN("server", "client", false, "client.shutdown", "safeIntegratedServerShutdown",
            "Let the singleplayer server finish saving on its own thread when Minecraft exits. Requires a restart."),
    QUEUE_CHUNK_SAVING("server", "server", false, "server.save", "queueChunkSaving",
            "Snapshot players and chunks on the same tick and queue disk writes in the background. Requires a restart."),
    FAST_COLLISION_QUERIES("server", "collision", false, "server.collision", "fastCollisionQueries",
            "Avoid translated collision-box allocations for rejected block shapes. Requires a restart."),
    FAST_ADVANCEMENT_NBT_PREDICATES("server", "advancement", false, "server.advancement", "fastAdvancementNbtPredicates",
            "Check selected-item advancement predicates without serializing the entire player. Requires a restart."),
    ZOMBIE_VILLAGER_PROFESSION_SYNC("server", "zombie-villager", false, "server.villager", "zombieVillagerProfessionSync",
            "Prevent recursive zombie-villager profession synchronization. Requires a restart."),
    CACHED_NEAT_LIGHTING_STATE("compatibility", "neat", true, "client.neat", "cachedNeatLightingState",
            "Use Minecraft's cached lighting state for Neat health bars. Disable if health bars leave incorrect lighting.", "neat"),
    CLEANUP_DISTANT_HORIZONS_LEVELS("compatibility", null, false, null, Scope.CLIENT, "cleanupDistantHorizonsLevels",
            "Release Distant Horizons render data for dimensions that are no longer in use.", "distanthorizons"),
    OPTIMIZE_DISTANT_HORIZONS_UPDATES("compatibility", "distanthorizons", true, "compat.distanthorizons",
            "optimizeDistantHorizonsUpdates",
            "Avoid temporary chunk hash objects and let the Distant Horizons worker sleep between updates. Requires a restart.", "distanthorizons"),
    RESTORE_CRIMSON_PORTAL_RENDER_STATE("compatibility", "thaumcraft-portal", true, "client.thaumcraft",
            "restoreCrimsonPortalRenderState",
            "Restore render state after drawing Thaumcraft's Lesser Crimson Portal, including in HUD previews.", "thaumcraft"),
    FAST_THAUMCRAFT_ASPECT_TOOLTIPS("compatibility", "thaumcraft-aspects", true, "client.thaumcraft.aspects",
            "fastThaumcraftAspectTooltips",
            "Reuse aspect lookups within a tooltip and index crafting recipes for first-time aspect lookups.", "thaumcraft"),
    INDEXED_GNOSSIC_VIGNETTE("compatibility", "totf", true, "client.totf", "indexedGnossicVignette",
            "Check only attacking Gnossics for the Traces of the Fallen drain vignette. Requires a restart.", "totf"),
    CACHED_SMOOTH_FONT_MATRICES("compatibility", "smoothfont", true, "client.smoothfont", "cachedSmoothFontMatrices",
            "Cache Smooth Font's model-view and projection matrix queries until OpenGL state changes.", "smoothfont"),
    FAST_BETTER_HUD_BLEND_STATE("compatibility", "betterhud", true, "client.betterhud", "fastBetterHudBlendState",
            "Force Better HUD blend-state refresh without OpenGL queries or blend-factor scans. Requires a restart.", "betterhud"),
    CACHED_RAILCRAFT_TANK_RENDERING("compatibility", "railcraft", true, "client.railcraft", "cachedRailcraftTankRendering",
            "Reuse Railcraft tank components when rendering. Disable if tank contents display incorrectly.", "railcraft"),
    ROOST_TEXTURE_RELOAD("compatibility", "roost", true, "client.roost", "roostTextureReload",
            "Avoid Roost's extra resource reload when custom chicken textures are already stitched.", "roost"),
    CACHED_BIOMES_O_PLENTY_FOG("compatibility", "biomesoplenty", true, "client.biomesoplenty", "cachedBiomesOPlentyFog",
            "Reuse Biomes O' Plenty fog-distance calculations until position, world, or render distance changes.", "biomesoplenty"),
    DYNAMIC_SURROUNDINGS_FOG_BLEND_RADIUS("compatibility", "dynamicsurroundings", true, "client.dynamicsurroundings",
            "dynamicSurroundingsFogBlendRadiusFix",
            "Refresh Dynamic Surroundings fog colors when the effective biome blend radius changes. Requires a restart.", "dsurround"),
    MUSIC_TRIGGERS_JUKEBOX_THREAD("compatibility", "musictriggers", true, "client.musictriggers",
            "musicTriggersJukeboxThread",
            "Scan for Music Triggers jukeboxes on the Minecraft client thread. Requires a restart.", "musictriggers"),
    MUSIC_TRIGGERS_SCANS("compatibility", "musictriggers-scans", true, "compat.musictriggers",
            "musicTriggersScans",
            "Honor the Music Triggers slow tick interval and share nearby entity scans during song selection. Requires a restart.",
            "musictriggers", "theimpossiblelibrary"),
    SKIP_COLLAPSED_REANIMATE_BONES("compatibility", null, false, null, Scope.CLIENT, "skipCollapsedReanimateBones",
            "Skip fully zero-scaled ReAnimate bone subtrees, including glow layers. Requires a restart."),
    ASTRAL_SORCERY("astralsorcery"),
    BLOOD_MAGIC("bloodmagic"),
    ZEN_UTILS("zenutils"),
    CHISEL_MISSING_SOUND("chisel"),
    LAZY_ENDER_IO_JEI_RECIPES("memory", "jei-enderio", true, "client.jei.enderio", "lazyEnderIoJeiRecipes",
            "Retain compact Ender IO tank recipe data and create display stacks on demand.", "jei", "enderio"),
    LAZY_THERMAL_JEI_RECIPES("memory", "jei-thermal", true, "client.jei.thermal", "lazyThermalJeiRecipes",
            "Retain compact Thermal Expansion transposer alternatives and create display stacks on demand.", "jei", "thermalexpansion"),
    LAZY_FORESTRY_JEI_RECIPES("memory", "jei-forestry", true, "client.jei.forestry", "lazyForestryJeiRecipes",
            "Retain compact Forestry bottler recipe data and create display stacks on demand.", "jei", "forestry"),
    FAST_JEI_SEARCH_INDEX("compatibility", "jei-search", true, "client.jei.search", "fastJeiSearchIndex",
            "Skip repeated scans of ingredient IDs while JEI builds its search index.", "jei"),
    INDEXED_JEI_TRANSFER_GROUPS("compatibility", "jei-transfer", true, "client.jei.transfer", "indexedJeiTransferGroups",
            "Index JEI transfer alternatives and skip assignments that cannot fill more recipe slots.", "jei"),
    JEI_TRANSFER_ON_RELEASE("compatibility", "jei-transfer-click", true, "client.jei.transferclick", "jeiTransferOnRelease",
            "Activate the JEI transfer button on release so its click does not reach the inventory underneath.", "jei"),
    JEI_MOUSE_TRANSFER_GUARD("compatibility", "jei-transfer-guard", true, "client.jei.transferguard", "jeiMouseTransferGuard",
            "Pause Mouse Tweaks in the recipe container until the server synchronizes a JEI transfer.", "jei", "mousetweaks"),
    AE2_JEI_TRANSFER_BUTTON("compatibility", null, false, null, Scope.CLIENT, "ae2JeiTransferButton",
            "Prevent AE2 terminals from crashing when JEI shows missing recipe ingredients. Requires a restart."),
    AE2_JEI_INGREDIENT_TOOLTIP("compatibility", null, false, null, Scope.CLIENT, "ae2JeiIngredientTooltip",
            "Prevent repeated missing and craftable tooltip lines in AE2 terminal recipe views. Requires a restart."),
    INDEX_TECH_REBORN_TILES("compatibility", "techreborn", true, "compat.techreborn", "indexTechRebornTiles",
            "Use Forge's tile discovery data instead of scanning all mods again during Tech Reborn startup. Requires a restart.", "techreborn", "reborncore"),
    INDEX_THAUMCRAFT_STARTUP_RECIPES("compatibility", "thaumcraft-startup", true, "compat.thaumcraft",
            "indexThaumcraftStartupRecipes",
            "Index fixed crafting outputs while Thaumcraft registers item aspects. Requires a restart.", "thaumcraft"),
    INDEX_PROJECTE_KNOWLEDGE("server", "projecte", true, "compat.projecte", "indexProjectEKnowledge",
            "Group ProjectE knowledge by item while building the Tome of Knowledge cache. Requires a restart.", "projecte"),
    FAST_PROJECTEX_TABLET_TRANSFERS("server", "projectex", true, "compat.projectex", "fastProjectExTabletTransfers",
            "Skip redundant inventory scans when filling the Arcane Tablet and repeated recipe lookups when taking its output.", "projectex"),
    BOUNDED_SCP_KILL_HISTORY("server", "scp-history", true, "compat.scp.history", "boundedScpKillHistory",
            "Keep the last 64 player kills for SCP Lockdown and ignore fake-player kills. Requires a restart.", "scp"),
    FAST_SCP_KILL_HISTORY_WRITES("server", "scp", true, "compat.scp", "fastScpKillHistoryWrites",
            "Avoid rewriting unchanged entity names when SCP Lockdown saves kill history. Requires a restart.", "scp"),
    SCP_ENTITY_TICK_FAST_PATH("scpEntityTickFastPath",
            "Reuse capability lookups within SCP Lockdown living-entity updates. Requires a restart.");

    enum Scope { CLIENT, SERVER, NONE }

    static final List<Fix> ALL = Collections.unmodifiableList(Arrays.asList(values()));

    final String module;
    final String config;
    final boolean late;
    final String mixinPrefix;
    final Scope scope;
    final String key;
    final String description;
    private final String[] requiredMods;
    boolean value;

    Fix(String module, String config, boolean late, String mixinPackage, String key, String description,
        String... requiredMods) {
        this(module, config, late, mixinPackage,
                mixinPackage.startsWith("client.") ? Scope.CLIENT : Scope.SERVER, key, description, requiredMods);
    }

    Fix(String mod) {
        this("compatibility", mod, true, "compat." + mod, Scope.NONE, null, null, mod);
    }

    Fix(String key, String description) {
        this("server", null, false, null, Scope.SERVER, key, description);
    }

    Fix(String module, String config, boolean late, String mixinPackage, Scope scope, String key, String description,
        String... requiredMods) {
        this.module = module;
        this.config = config == null ? null : "mixins.thalliumfixes." + config + ".json";
        this.late = late;
        this.mixinPrefix = mixinPackage == null ? null : "me.landon9999.thalliumfixes.mixin." + mixinPackage + ".";
        this.scope = scope;
        this.key = key;
        this.description = description;
        this.requiredMods = requiredMods;
    }

    public boolean enabled() {
        if (scope == Scope.NONE) return true;
        return scope == Scope.CLIENT ? ClientFixesConfig.enabled(this) : ServerFixesConfig.enabled(this);
    }

    boolean supportsFermiumServer(boolean wrapMethodAvailable) {
        switch (this) {
            case FAST_COLLISION_QUERIES:
            case ASTRAL_SORCERY:
            case FAST_PROJECTEX_TABLET_TRANSFERS:
            case MUSIC_TRIGGERS_SCANS:
            case ZEN_UTILS:
                return wrapMethodAvailable;
            case OPTIMIZE_DISTANT_HORIZONS_UPDATES:
            case INDEX_TECH_REBORN_TILES:
            case INDEX_THAUMCRAFT_STARTUP_RECIPES:
            case INDEX_PROJECTE_KNOWLEDGE:
            case QUEUE_CHUNK_SAVING:
            case FAST_ADVANCEMENT_NBT_PREDICATES:
            case ZOMBIE_VILLAGER_PROFESSION_SYNC:
            case BLOOD_MAGIC:
            case CHISEL_MISSING_SOUND:
            case BOUNDED_SCP_KILL_HISTORY:
            case FAST_SCP_KILL_HISTORY_WRITES:
                return true;
            default:
                return false;
        }
    }

    boolean fermiumServerModsAllow(Predicate<String> modPresent) {
        return modsLoaded(modPresent)
                && !(UniversalTweaksMixinPolicy.overlaps(this) && modPresent.test("universaltweaks"));
    }

    boolean modsLoaded(Predicate<String> modPresent) {
        for (String mod : requiredMods) if (!modPresent.test(mod)) return false;
        return true;
    }
}
