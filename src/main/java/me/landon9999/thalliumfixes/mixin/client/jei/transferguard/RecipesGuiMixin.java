package me.landon9999.thalliumfixes.mixin.client.jei.transferguard;

import com.llamalad7.mixinextras.sugar.Local;
import me.landon9999.thalliumfixes.client.jei.transfer.TransferInputGuard;
import mezz.jei.gui.recipes.RecipesGui;
import net.minecraft.inventory.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = RecipesGui.class, remap = false)
public abstract class RecipesGuiMixin {
    @Inject(method = "transferRecipe", at = @At(value = "INVOKE", target = "Lmezz/jei/gui/recipes/RecipesGui;close()V"),
            require = 1, allow = 1)
    private void thalliumfixes$beginTransferGuard(CallbackInfoReturnable<Boolean> cir, @Local Container container) {
        TransferInputGuard.begin(container);
    }
}
