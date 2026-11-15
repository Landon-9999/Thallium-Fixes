package dev.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.PluginContext;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbPlugin;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import net.minecraft.launchwrapper.Launch;

import java.lang.reflect.Method;
import java.util.function.Supplier;

public final class ThalliumFixesRfbPlugin implements RfbPlugin {
    @Override
    public RfbClassTransformer[] makeTransformers() {
        return new RfbClassTransformer[] {
                new PropertyDefaultsTransformer(), new MixinOpcodeFieldsTransformer(), new SmoothFontMatrixTransformer(),
                new ForgeListenerListTransformer(),
                new VintageFixTextureTransformer(),
                new ScpEntityTickTransformer(), new ZenUtilsMixinTransformer()
        };
    }

    @Override
    public void onConstruction(PluginContext context) {
        if (!Boolean.TRUE.equals(Launch.blackboard.get("lwjgl3ify:rfb-booted"))) {
            throw new IllegalStateException("Thallium Fixes requires Thallium Relauncher");
        }
        Launch.classLoader.addClassLoaderExclusion("dev.thalliumfixes.client.smoothfont.SmoothFontMatrixCache");
        Launch.classLoader.addURL(context.pluginMetadataById().get("lwjgl3ify").classpathEntry());
        Launch.classLoader.addURL(context.pluginMetadataById().get("thalliumfixes").classpathEntry());
        try {
            Class<?> registry = Class.forName(
                    "me.eigenraven.lwjgl3ify.compat.mixinloader.MixinRegistry", true, Launch.classLoader);
            Method enqueue = registry.getMethod("enqueueMixin", boolean.class, String.class, Supplier.class);
            Class<?> config = Class.forName("dev.thalliumfixes.core.ThalliumFixesConfig", false, Launch.classLoader);
            Method enabled = config.getMethod("allowMixinConfig", String.class);
            enqueue(enqueue, enabled, false, "mixins.thalliumfixes.client.json");
            enqueue(enqueue, enabled, false, "mixins.thalliumfixes.server.json");
            enqueue(enqueue, enabled, false, "mixins.thalliumfixes.collision.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.neat.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.smoothfont.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.roost.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.biomesoplenty.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.astralsorcery.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.bloodmagic.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.distanthorizons.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.zenutils.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.jei-enderio.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.jei-thermal.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.jei-forestry.json");
            enqueue(enqueue, enabled, true, "mixins.thalliumfixes.jei-transfer.json");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Thallium Fixes requires Thallium Relauncher's native mixin-loading API", e);
        }
    }

    private static void enqueue(Method enqueue, Method enabled, boolean late, String config)
            throws ReflectiveOperationException {
        Supplier<Boolean> condition = () -> {
            try {
                return (Boolean) enabled.invoke(null, config);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not configure " + config, e);
            }
        };
        enqueue.invoke(null, late, config, condition);
    }
}
