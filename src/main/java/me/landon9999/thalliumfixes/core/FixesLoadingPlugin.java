package me.landon9999.thalliumfixes.core;

import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.fml.common.asm.transformers.AccessTransformer;
import net.minecraftforge.fml.relauncher.CoreModManager;
import net.minecraftforge.fml.relauncher.FMLLaunchHandler;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.function.Supplier;

@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.SortingIndex(-1)
public final class FixesLoadingPlugin implements IFMLLoadingPlugin {
    private static boolean thalliumActive() {
        return Boolean.TRUE.equals(Launch.blackboard.get("thalliumrelauncher:rfb-booted"));
    }

    @Override
    public void injectData(Map<String, Object> data) {
        if (!activate(thalliumActive(), FMLLaunchHandler.side().isServer(), Launch.classLoader)) return;
        File jar = (File) data.get("coremodLocation");
        if (jar != null && CoreModManager.getIgnoredMods().remove(jar.getName())) {
            CoreModManager.getReparseableCoremods().add(jar.getName());
        }
    }

    static boolean activate(boolean thallium, boolean server, ClassLoader loader) {
        if (thallium) return true;
        if (!server) return false;
        Class<?> fermium;
        try {
            fermium = Class.forName("fermiumbooter.FermiumRegistryAPI", false, loader);
        } catch (ClassNotFoundException absent) {
            return false;
        }
        try {
            Method enqueue = fermium.getMethod("enqueueMixin", boolean.class, String.class, Supplier.class);
            ThalliumFixesConfig.enqueueFermiumServerMixins(enqueue);
            return true;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not register Thallium Fixes server mixins with FermiumBooter", e);
        }
    }

    @Override public String[] getASMTransformerClass() { return null; }
    @Override public String getModContainerClass() { return null; }
    @Override public String getSetupClass() { return null; }

    @Override
    public String getAccessTransformerClass() {
        return thalliumActive() && FMLLaunchHandler.side().isClient() ? ClientAccess.class.getName() : null;
    }

    public static final class ClientAccess extends AccessTransformer {
        public ClientAccess() throws IOException {
            super("META-INF/thalliumfixes_at.cfg");
        }
    }
}
