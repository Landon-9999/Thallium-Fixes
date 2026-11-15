package dev.thalliumfixes.core;

import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.fml.common.Loader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class ThalliumFixesConfig {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes");
    private static final Set<String> MODULES = new LinkedHashSet<>(Arrays.asList("memory", "server", "compatibility"));
    private static final Properties SETTINGS = new Properties();
    private static final Properties MIXIN_MODULES = new Properties();
    private static final File DIRECTORY = new File(Launch.minecraftHome, "config/thalliumfixes");
    private static boolean initialized;

    static {
        try {
            Files.createDirectories(DIRECTORY.toPath());
            Path file = DIRECTORY.toPath().resolve("modules.properties");
            Properties loaded = new Properties();
            if (Files.exists(file)) try (InputStream in = Files.newInputStream(file)) { loaded.load(in); }
            for (String module : MODULES) {
                String key = "module." + module;
                SETTINGS.setProperty(key, loaded.getProperty(key, "true"));
            }
            if (!Files.exists(file) || !SETTINGS.equals(loaded)) {
                try (OutputStream out = Files.newOutputStream(file)) { SETTINGS.store(out, "Thallium Fixes - restart Minecraft after changes"); }
            }
            try (InputStream in = ThalliumFixesConfig.class.getResourceAsStream("/thalliumfixes-mixin-modules.properties")) {
                if (in == null) throw new IOException("Missing module registry");
                MIXIN_MODULES.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not initialize Thallium Fixes configuration", e);
        }
    }

    private ThalliumFixesConfig() {
    }

    public static synchronized void initialize() {
        if (initialized) return;
        initialized = true;
        for (String module : MODULES) LOG.info("Module {}: {}", module, enabled(module));
    }

    public static boolean enabled(String module) {
        if (!MODULES.contains(module)) throw new IllegalArgumentException("Unknown module " + module);
        return Boolean.parseBoolean(SETTINGS.getProperty("module." + module));
    }

    public static boolean allowMixinConfig(String config) {
        initialize();
        switch (config) {
            case "mixins.thalliumfixes.client.json":
                return enabled("memory");
            case "mixins.thalliumfixes.server.json":
                return enabled("server") && ServerFixesConfig.queueChunkSaving;
            case "mixins.thalliumfixes.collision.json":
                return enabled("server") && ServerFixesConfig.fastCollisionQueries;
            case "mixins.thalliumfixes.neat.json":
                return enabled("compatibility") && Loader.isModLoaded("neat")
                        && ClientFixesConfig.cachedNeatLightingState;
            case "mixins.thalliumfixes.smoothfont.json":
                return enabled("compatibility") && Loader.isModLoaded("smoothfont")
                        && ClientFixesConfig.cachedSmoothFontMatrices;
            case "mixins.thalliumfixes.roost.json":
                return enabled("compatibility") && Loader.isModLoaded("roost")
                        && ClientFixesConfig.roostTextureReload;
            case "mixins.thalliumfixes.biomesoplenty.json":
                return enabled("compatibility") && Loader.isModLoaded("biomesoplenty")
                        && ClientFixesConfig.cachedBiomesOPlentyFog;
            case "mixins.thalliumfixes.astralsorcery.json":
                return enabled("compatibility") && Loader.isModLoaded("astralsorcery");
            case "mixins.thalliumfixes.bloodmagic.json":
                return enabled("compatibility") && Loader.isModLoaded("bloodmagic");
            case "mixins.thalliumfixes.distanthorizons.json":
                return enabled("compatibility") && Loader.isModLoaded("distanthorizons");
            case "mixins.thalliumfixes.zenutils.json":
                return enabled("compatibility") && Loader.isModLoaded("zenutils");
            case "mixins.thalliumfixes.jei-enderio.json":
                return enabled("memory") && Loader.isModLoaded("jei") && Loader.isModLoaded("enderio")
                        && ClientFixesConfig.lazyEnderIoJeiRecipes;
            case "mixins.thalliumfixes.jei-thermal.json":
                return enabled("memory") && Loader.isModLoaded("jei") && Loader.isModLoaded("thermalexpansion")
                        && ClientFixesConfig.lazyThermalJeiRecipes;
            case "mixins.thalliumfixes.jei-forestry.json":
                return enabled("memory") && Loader.isModLoaded("jei") && Loader.isModLoaded("forestry")
                        && ClientFixesConfig.lazyForestryJeiRecipes;
            case "mixins.thalliumfixes.jei-transfer.json":
                return enabled("compatibility") && Loader.isModLoaded("jei")
                        && ClientFixesConfig.indexedJeiTransferGroups;
            default:
                throw new IllegalArgumentException("Unknown mixin configuration " + config);
        }
    }

    public static boolean allowMixin(String mixin) {
        String module = MIXIN_MODULES.getProperty(mixin);
        if (module == null) throw new IllegalStateException("Mixin has no module assignment: " + mixin);
        if (mixin.startsWith("dev.thalliumfixes.mixin.client.")) {
            return enabled(module) && ClientFixesConfig.allows(mixin);
        }
        if (mixin.startsWith("dev.thalliumfixes.mixin.server.collision.")) {
            return enabled(module) && ServerFixesConfig.fastCollisionQueries;
        }
        return enabled(module) && (!mixin.startsWith("dev.thalliumfixes.mixin.server.save.")
                || ServerFixesConfig.queueChunkSaving);
    }
}
