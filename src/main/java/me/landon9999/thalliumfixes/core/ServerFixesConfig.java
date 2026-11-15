package me.landon9999.thalliumfixes.core;

import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class ServerFixesConfig {
    public static final int autosaveChunkBudget;

    static {
        Configuration config = new Configuration(new File(Launch.minecraftHome, "config/thalliumfixes/server.cfg"));
        config.load();
        for (Fix fix : Fix.ALL) {
            if (fix.scope == Fix.Scope.SERVER) {
                fix.value = config.get("server", fix.key, true, fix.description).getBoolean();
            }
        }
        autosaveChunkBudget = config.getInt("autosaveChunkBudget", "server", 4, 0, 24,
                "Maximum chunks serialized per server tick across all dimensions. Zero uses vanilla autosaves. Requires a restart.");
        config.getCategory("server").setRequiresMcRestart(true);
        if (config.hasChanged()) config.save();
    }

    private ServerFixesConfig() {
    }

    static boolean enabled(Fix fix) {
        return fix.value;
    }
}
