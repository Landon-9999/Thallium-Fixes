package me.landon9999.thalliumfixes.mixin.client.loadingtips;

import alexiil.mc.mod.load.ClsManager;
import me.landon9999.thalliumfixes.client.loadingtips.LoadingTipLayout;
import net.minecraft.client.gui.FontRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "alexiil.mc.mod.load.baked.render.BakedTextRender", remap = false)
public abstract class BakedTextRenderMixin implements LoadingTipLayout.Target {
    @Shadow private double _width;
    @Shadow private double _scale;
    @Unique private LoadingTipLayout thalliumfixes$tip;

    @Override
    public void thalliumfixes$enableTipWrapping() {
        thalliumfixes$tip = new LoadingTipLayout();
    }

    @Redirect(method = "render", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;FFIZ)I"))
    private int thalliumfixes$drawTip(FontRenderer font, String text, float x, float y, int color, boolean shadow) {
        if (thalliumfixes$tip == null) return font.drawString(text, x, y, color, shadow);
        return thalliumfixes$tip.draw(font, text, x, y, color, shadow, _width, _scale, ClsManager.RESOLUTION.getWidth());
    }
}
