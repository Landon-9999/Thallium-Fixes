package me.landon9999.thalliumfixes.mixin.client.jei.transferclick;

import com.llamalad7.mixinextras.sugar.Local;
import mezz.jei.gui.recipes.RecipeLayout;
import mezz.jei.gui.recipes.RecipesGui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = RecipesGui.class, remap = false)
public abstract class RecipesGuiMixin extends GuiScreen {
    @Unique private RecipeLayout thalliumfixes$pressedLayout;
    @Unique private boolean thalliumfixes$maxTransfer;
    @Unique private boolean thalliumfixes$partial;

    @Invoker("transferRecipe")
    protected abstract boolean thalliumfixes$transferRecipe(RecipeLayout layout, boolean maxTransfer);

    @Inject(method = {"actionPerformed", "func_146284_a"}, at = @At(value = "INVOKE",
            target = "Lmezz/jei/gui/recipes/RecipesGui;transferRecipe(Lmezz/jei/gui/recipes/RecipeLayout;Z)Z"),
            cancellable = true, require = 1, allow = 1)
    private void thalliumfixes$pressTransfer(GuiButton button, CallbackInfo ci, @Local RecipeLayout layout,
                                             @Local boolean maxTransfer) {
        thalliumfixes$partial = button.enabled && thalliumfixes$isPartialTransfer(button);
        thalliumfixes$pressedLayout = layout;
        thalliumfixes$maxTransfer = maxTransfer;
        ci.cancel();
    }

    @Override
    protected void mouseReleased(int x, int y, int button) {
        super.mouseReleased(x, y, button);
        if (button != 0 || thalliumfixes$pressedLayout == null) return;
        RecipeLayout layout = thalliumfixes$pressedLayout;
        thalliumfixes$pressedLayout = null;
        GuiButton transfer = layout.getRecipeTransferButton();
        if (!buttonList.contains(transfer) || !transfer.visible) return;
        if (transfer.mousePressed(mc, x, y) || (thalliumfixes$partial && thalliumfixes$isPartialTransfer(transfer)
                && x >= transfer.x && y >= transfer.y && x < transfer.x + transfer.width && y < transfer.y + transfer.height)) {
            thalliumfixes$transferRecipe(layout, thalliumfixes$maxTransfer);
        }
    }

    @Unique
    private static boolean thalliumfixes$isPartialTransfer(GuiButton button) {
        if (!(button instanceof RecipeTransferButtonAccessor)) return false;
        Object error = ((RecipeTransferButtonAccessor) button).thalliumfixes$transferError();
        return error != null && error.getClass().getName().equals("appeng.integration.modules.jei.JEIMissingItem");
    }

    @Override
    public void onGuiClosed() {
        thalliumfixes$pressedLayout = null;
        super.onGuiClosed();
    }
}
