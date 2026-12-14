package me.landon9999.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.PluginContext;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbPlugin;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import net.minecraft.launchwrapper.Launch;

import java.lang.reflect.Method;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class ThalliumFixesRfbPlugin implements RfbPlugin {
    @Override
    public RfbClassTransformer[] makeTransformers() {
        return new RfbClassTransformer[] {
                new PropertyDefaultsTransformer(), new MixinOpcodeFieldsTransformer(), new SmoothFontMatrixTransformer(),
                new ForgeListenerListTransformer(),
                new VintageFixTextureTransformer(),
                new JeiTransferButtonTransformer(),
                new Ae2JeiIngredientTooltipTransformer(),
                new ScpEntityTickTransformer(), new ZenUtilsMixinTransformer(),
                new ImpossibleLibraryClassDefinitionTransformer(), new ToolFactoryLookupTransformer(),
                new LibrarianLibGsonTransformer(), new ReAnimateCollapsedBoneTransformer(),
                new BundleMouseTweaksTransformer()
        };
    }

    @Override
    public void onConstruction(PluginContext context) {
        if (!Boolean.TRUE.equals(Launch.blackboard.get("thalliumrelauncher:rfb-booted"))) {
            throw new IllegalStateException("Thallium Fixes requires Thallium Relauncher");
        }
        Launch.classLoader.addClassLoaderExclusion("me.landon9999.thalliumfixes.client.smoothfont.SmoothFontMatrixCache");
        Launch.classLoader.addURL(context.pluginMetadataById().get("thalliumrelauncher").classpathEntry());
        Launch.classLoader.addURL(context.pluginMetadataById().get("thalliumfixes").classpathEntry());
        try {
            Class<?> registry = Class.forName(
                    "me.eigenraven.lwjgl3ify.compat.mixinloader.MixinRegistry", true, Launch.classLoader);
            Method enqueue = registry.getMethod("enqueueMixin", boolean.class, String.class, Supplier.class);
            Class<?> mixinHost = Class.forName("org.spongepowered.asm.mixin.Mixins", false, Launch.classLoader);
            Class<?> filterRegistry = Class.forName(registry.getName(), true, mixinHost.getClassLoader());
            Method registerFilter = filterRegistry.getMethod("registerMixinFilter", Predicate.class);
            Class<?> ownership = Class.forName(
                    "me.landon9999.thalliumfixes.core.UniversalTweaksMixinPolicy", true, Launch.classLoader);
            registerFilter.invoke(null, ownership.getConstructor().newInstance());
            Class<?> config = Class.forName("me.landon9999.thalliumfixes.core.ThalliumFixesConfig", false, Launch.classLoader);
            config.getMethod("enqueueMixins", Method.class).invoke(null, enqueue);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Thallium Fixes requires Thallium Relauncher's native mixin-loading API", e);
        }
    }
}
