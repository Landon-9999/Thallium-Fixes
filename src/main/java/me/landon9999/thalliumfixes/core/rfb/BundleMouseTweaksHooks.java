package me.landon9999.thalliumfixes.core.rfb;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

import java.util.HashMap;
import java.util.Map;

public final class BundleMouseTweaksHooks {
    private static final String LEGACY_VERSION = "2.10";
    private static final String LEGACY_PATCH_VERSION = "2.10.1";

    private BundleMouseTweaksHooks() {
    }

    public static Map<String, Object> descriptor(String className, Map<String, Object> descriptor) {
        if (!"surreal.bundles.Bundles".equals(className)
                || !(descriptor.get("dependencies") instanceof String dependencies)
                || !dependencies.contains(";after:mousetweaks@[3.0,)")) return descriptor;
        Map<String, Object> patched = new HashMap<>(descriptor);
        patched.put("dependencies", dependencies.replace(";after:mousetweaks@[3.0,)",
                ";after:mousetweaks@[" + LEGACY_VERSION + "],[" + LEGACY_PATCH_VERSION + "],[3.0,)"));
        return patched;
    }

    public static boolean useUpstreamMixin(String modId) {
        if (!Loader.isModLoaded(modId)) return false;
        ModContainer mod = Loader.instance().getIndexedModList().get(modId);
        String version = mod.getVersion();
        return !LEGACY_VERSION.equals(version) && !LEGACY_PATCH_VERSION.equals(version);
    }

    public static boolean canDrag(Object first, Object second) {
        return !BundleItem.ID.equals(((ItemStack) first).getItem().getRegistryName())
                && !BundleItem.ID.equals(((ItemStack) second).getItem().getRegistryName());
    }

    private static final class BundleItem {
        private static final ResourceLocation ID = new ResourceLocation("bundles", "bundle");
    }
}
