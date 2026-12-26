package me.landon9999.thalliumfixes.mixin.client.resourcepacks;

import me.landon9999.thalliumfixes.client.resourcepacks.PackTextLayout;
import net.minecraft.client.gui.FontRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FontRenderer.class)
public abstract class FontRendererMixin {
    @Inject(method = "onResourceManagerReload", at = @At("RETURN"))
    private void thalliumfixes$invalidatePackText(CallbackInfo ci) {
        PackTextLayout.invalidateFonts();
    }
}
