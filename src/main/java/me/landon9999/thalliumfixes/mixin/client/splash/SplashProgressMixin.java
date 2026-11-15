package me.landon9999.thalliumfixes.mixin.client.splash;

import net.minecraftforge.fml.client.SplashProgress;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.IntBuffer;

@Mixin(value = SplashProgress.class, remap = false)
public abstract class SplashProgressMixin {
    @Shadow @Final @Mutable
    private static IntBuffer buf;

    @Shadow
    private static Thread thread;

    @Inject(method = "finish", at = @At("RETURN"))
    private static void thalliumfixes$releaseUploadBuffer(CallbackInfo ci) {
        if (thread == null || !thread.isAlive()) {
            buf = null;
        }
    }
}
