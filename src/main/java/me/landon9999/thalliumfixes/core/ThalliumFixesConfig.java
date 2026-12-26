package me.landon9999.thalliumfixes.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.fml.common.Loader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class ThalliumFixesConfig {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes");
    private static final Set<String> MODULES = new LinkedHashSet<>(Arrays.asList("memory", "server", "compatibility"));
    private static final Properties SETTINGS = new Properties();
    private static final Map<String, List<Fix>> MIXIN_CONFIGS = new LinkedHashMap<>();
    private static final Map<String, Fix> MIXINS = new HashMap<>();
    private static final File DIRECTORY = new File(Launch.minecraftHome, "config/thalliumfixes");
    private static final String ASPECT_TOOLTIP_PASS = "mixins.thalliumfixes.thaumcraft-tooltip-pass.json";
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
            for (Fix fix : Fix.ALL) {
                if (fix.config != null) MIXIN_CONFIGS.computeIfAbsent(fix.config, ignored -> new ArrayList<>()).add(fix);
            }
            for (Map.Entry<String, List<Fix>> entry : MIXIN_CONFIGS.entrySet()) {
                registerMixins(entry.getKey(), entry.getValue());
            }
            registerMixins(ASPECT_TOOLTIP_PASS, Collections.singletonList(Fix.FAST_THAUMCRAFT_ASPECT_TOOLTIPS));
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

    public static void enqueueMixins(Method enqueue) throws ReflectiveOperationException {
        Predicate<String> modPresent = earlyModPresence(enqueue);
        enqueue.invoke(null, false, ASPECT_TOOLTIP_PASS, (Supplier<Boolean>) () -> modPresent.test("thaumcraft"));
        for (Map.Entry<String, List<Fix>> entry : MIXIN_CONFIGS.entrySet()) {
            String config = entry.getKey();
            Supplier<Boolean> condition = () -> allowMixinConfig(config);
            enqueue.invoke(null, entry.getValue().get(0).late, config, condition);
        }
    }

    public static void enqueueFermiumServerMixins(Method enqueue) throws ReflectiveOperationException {
        Predicate<String> earlyModPresent = earlyModPresence(enqueue);
        boolean wrapMethodAvailable = enqueue.getDeclaringClass().getResource(
                "/com/llamalad7/mixinextras/injector/wrapmethod/WrapMethod.class") != null;
        for (Fix fix : Fix.ALL) {
            if (!fix.supportsFermiumServer(wrapMethodAvailable)) continue;
            Supplier<Boolean> condition = () -> {
                Predicate<String> modPresent = fix.late ? Loader::isModLoaded : earlyModPresent;
                return enabled(fix.module) && fix.enabled() && fix.fermiumServerModsAllow(modPresent);
            };
            enqueue.invoke(null, fix.late, fix.config, condition);
        }
    }

    private static Predicate<String> earlyModPresence(Method enqueue) throws NoSuchMethodException {
        Method isModPresent = enqueue.getDeclaringClass().getMethod("isModPresent", String.class);
        return mod -> {
            try {
                return (boolean) isModPresent.invoke(null, mod);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not query early mod presence: " + mod, e);
            }
        };
    }

    public static boolean allowClientFix(Fix fix) {
        return enabled(fix.module) && fix.modsLoaded(Loader::isModLoaded) && fix.enabled();
    }

    public static boolean allowMixinConfig(String config) {
        initialize();
        List<Fix> fixes = MIXIN_CONFIGS.get(config);
        if (fixes == null) throw new IllegalArgumentException("Unknown mixin configuration " + config);
        boolean sharedConfig = fixes.size() > 1;
        for (Fix fix : fixes) {
            if (enabled(fix.module) && fix.modsLoaded(mod -> Loader.isModLoaded(mod)) && (sharedConfig || fix.enabled())) return true;
        }
        return false;
    }

    private static final class LoadingTips {
        static final boolean SUPPORTED = LoadingScreenCompatibility.supports(Launch.classLoader);
    }

    static boolean supportsTabletTransfers(String version) {
        return switch (version) {
            case "1.1.0.33", "1.1.0.34", "1.2.0.35", "1.2.0.36",
                 "1.2.0.37", "1.2.0.38", "1.2.0.39", "1.2.0.40" -> true;
            default -> false;
        };
    }

    public static boolean allowMixin(String mixin) {
        Fix fix = MIXINS.get(mixin);
        if (fix == null) throw new IllegalStateException("Mixin has no fix assignment: " + mixin);
        if (!enabled(fix.module) || !fix.enabled()) return false;
        if (fix == Fix.WRAP_LOADING_TIPS) return LoadingTips.SUPPORTED;
        if (fix == Fix.FORGE_FLUID_ALLOCATIONS) {
            return Launch.classLoader.getResource("git/jbredwards/fluidlogged_api/mod/asm/ASMHandler.class") == null;
        }
        if (fix == Fix.FAST_PROJECTEX_TABLET_TRANSFERS) {
            return supportsTabletTransfers(Loader.instance().getIndexedModList().get("projectex").getVersion());
        }
        if (fix == Fix.MUSIC_TRIGGERS_SCANS) {
            return "7.0.4".equals(Loader.instance().getIndexedModList().get("musictriggers").getVersion())
                    && "0.4.7".equals(Loader.instance().getIndexedModList().get("theimpossiblelibrary").getVersion());
        }
        if (fix != Fix.INDEX_TECH_REBORN_TILES) return true;
        return "2.27.3.1084".equals(Loader.instance().getIndexedModList().get("techreborn").getVersion())
                && "3.19.5".equals(Loader.instance().getIndexedModList().get("reborncore").getVersion());
    }

    private static void registerMixins(String config, List<Fix> fixes) throws IOException {
        try (InputStream in = ThalliumFixesConfig.class.getResourceAsStream("/" + config)) {
            if (in == null) throw new IOException("Missing mixin configuration " + config);
            JsonObject json = new JsonParser().parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            String prefix = json.get("package").getAsString() + ".";
            for (String side : Arrays.asList("mixins", "client", "server")) {
                if (!json.has(side)) continue;
                for (JsonElement element : json.getAsJsonArray(side)) {
                    String mixin = prefix + element.getAsString();
                    Fix owner = null;
                    for (Fix fix : fixes) {
                        if (mixin.startsWith(fix.mixinPrefix)) {
                            owner = fix;
                            break;
                        }
                    }
                    if (owner == null) throw new IllegalStateException("Mixin has no fix assignment: " + mixin);
                    MIXINS.put(mixin, owner);
                }
            }
        }
    }
}
