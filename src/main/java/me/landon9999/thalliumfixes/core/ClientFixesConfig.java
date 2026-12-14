// SPDX-License-Identifier: GPL-3.0-only
package me.landon9999.thalliumfixes.core;

import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class ClientFixesConfig {
    private static final Configuration CONFIG = new Configuration(
            new File(Launch.minecraftHome, "config/thalliumfixes/client.cfg"));

    static {
        reload();
    }

    private ClientFixesConfig() {
    }

    public static void reload() {
        CONFIG.load();
        for (Fix fix : Fix.ALL) {
            if (fix.scope == Fix.Scope.CLIENT) {
                boolean enabledByDefault = fix != Fix.LIMIT_TEXTURE_RESOLUTION;
                fix.value = CONFIG.get("client", fix.key, enabledByDefault, fix.description).getBoolean();
            }
        }
        CONFIG.getCategory("client").setRequiresMcRestart(true);
        if (CONFIG.hasChanged()) CONFIG.save();
    }

    public static Configuration configuration() {
        return CONFIG;
    }

    static boolean enabled(Fix fix) {
        return fix.value;
    }
}
