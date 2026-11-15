package me.landon9999.thalliumfixes.mixin.client.smoothfont;

import me.landon9999.thalliumfixes.client.smoothfont.SmoothFontMatrixCache;
import net.minecraft.client.renderer.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.nio.FloatBuffer;

@Pseudo
@Mixin(targets = "bre.smoothfont.FontRendererHook", remap = false)
public abstract class SmoothFontMatrixQueryMixin {
    @Redirect(method = "renderStringAtPosEnterHook(Ljava/lang/String;ZZ)V", remap = false,
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GlStateManager;getFloat(ILjava/nio/FloatBuffer;)V",
                    remap = true), require = 2, allow = 2)
    private void thalliumfixes$copyCachedMatrix(int pname, FloatBuffer params) {
        if (!SmoothFontMatrixCache.copy(pname, params)) {
            GlStateManager.getFloat(pname, params);
            SmoothFontMatrixCache.capture(pname, params);
        }
    }
}
