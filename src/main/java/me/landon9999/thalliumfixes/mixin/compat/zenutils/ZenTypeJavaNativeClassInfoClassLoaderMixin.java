package me.landon9999.thalliumfixes.mixin.compat.zenutils;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "youyihj.zenutils.impl.zenscript.nat.ZenTypeJavaNative$ClassInfoClassLoader", remap = false)
public abstract class ZenTypeJavaNativeClassInfoClassLoaderMixin {
    @WrapMethod(method = "findClass", remap = false)
    private Class<?> thalliumfixes$loadPlatformClass(String name, Operation<Class<?>> original) {
        if (name.startsWith("java.") || name.startsWith("javax.")
                || name.startsWith("sun.") || name.startsWith("jdk.")) {
            try {
                return ClassLoader.getSystemClassLoader().loadClass(name);
            } catch (ClassNotFoundException ignored) {
            }
        }
        return original.call(name);
    }
}
