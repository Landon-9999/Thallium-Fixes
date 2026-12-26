package me.landon9999.thalliumfixes.mixin.client.loadingtips;

import alexiil.mc.mod.load.baked.render.BakedTextRenderStatic;
import alexiil.mc.mod.load.json.subtypes.JsonRenderText;
import me.landon9999.thalliumfixes.client.loadingtips.LoadingTipLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "alexiil.mc.mod.load.json.subtypes.JsonRenderText", remap = false)
public abstract class JsonRenderTextMixin {
    @Inject(method = "actuallyBake(Lalexiil/mc/mod/load/repackage/buildcraft/lib/expression/FunctionContext;)"
            + "Lalexiil/mc/mod/load/baked/render/BakedTextRenderStatic;", at = @At("RETURN"))
    private void thalliumfixes$identifyTip(CallbackInfoReturnable<BakedTextRenderStatic> ci) {
        JsonRenderText element = (JsonRenderText) (Object) this;
        if (LoadingTipLayout.centered(element.positionType) && LoadingTipLayout.centered(element.offsetPos)
                && element.text.contains("tip(")) {
            ((LoadingTipLayout.Target) ci.getReturnValue()).thalliumfixes$enableTipWrapping();
        }
    }
}
