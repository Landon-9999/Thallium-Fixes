package me.landon9999.thalliumfixes.compat.bloodmagic;

import java.util.Map;

public final class BloodMagicWorldCleanup {
    private BloodMagicWorldCleanup() {
    }

    public static void unload(Map<?, ?> forceSpawnMap, Map<?, ?> preventSpawnMap, Object world) {
        forceSpawnMap.remove(world);
        preventSpawnMap.remove(world);
    }
}
