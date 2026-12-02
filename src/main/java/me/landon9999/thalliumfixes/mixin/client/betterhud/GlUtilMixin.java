package me.landon9999.thalliumfixes.mixin.client.betterhud;

import net.minecraft.client.renderer.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "jobicade.betterhud.util.GlUtil", remap = false)
public abstract class GlUtilMixin {
    @Inject(method = "blendFuncSafe", at = @At("HEAD"), cancellable = true)
    private static void thalliumfixes$refreshBlendState(GlStateManager.SourceFactor source,
                                                     GlStateManager.DestFactor destination,
                                                     GlStateManager.SourceFactor sourceAlpha,
                                                     GlStateManager.DestFactor destinationAlpha,
                                                     CallbackInfo ci) {
        GlStateManager.tryBlendFuncSeparate(source == GlStateManager.SourceFactor.ZERO
                        ? GlStateManager.SourceFactor.ONE : GlStateManager.SourceFactor.ZERO,
                destination, sourceAlpha, destinationAlpha);
        GlStateManager.tryBlendFuncSeparate(source, destination, sourceAlpha, destinationAlpha);
        ci.cancel();
    }
}
