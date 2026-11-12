package dev.thalliumfixes.core;

import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class ServerFixesConfig {
    public static final boolean queueChunkSaving;
    public static final int autosaveChunkBudget;
    public static final boolean fastCollisionQueries;
    public static final boolean scpEntityTickFastPath;

    static {
        Configuration config = new Configuration(new File(Launch.minecraftHome, "config/thalliumfixes/server.cfg"));
        config.load();
        queueChunkSaving = config.get("server", "queueChunkSaving", true,
                "Queue chunk writes and spread automatic world saves across ticks. Requires a restart.").getBoolean();
        autosaveChunkBudget = config.getInt("autosaveChunkBudget", "server", 4, 0, 24,
                "Maximum chunks serialized per server tick across all dimensions. Zero uses vanilla autosaves. Requires a restart.");
        fastCollisionQueries = config.get("server", "fastCollisionQueries", true,
                "Avoid translated collision-box allocations for rejected block shapes. Requires a restart.").getBoolean();
        scpEntityTickFastPath = config.get("server", "scpEntityTickFastPath", true,
                "Reuse capability lookups within SCP Lockdown living-entity updates. Requires a restart.").getBoolean();
        config.getCategory("server").setRequiresMcRestart(true);
        if (config.hasChanged()) config.save();
    }

    private ServerFixesConfig() {
    }
}
