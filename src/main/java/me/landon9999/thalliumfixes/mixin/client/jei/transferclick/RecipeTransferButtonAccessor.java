package me.landon9999.thalliumfixes.mixin.client.jei.transferclick;

import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.gui.recipes.RecipeTransferButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = RecipeTransferButton.class, remap = false)
public interface RecipeTransferButtonAccessor {
    @Accessor("recipeTransferError")
    IRecipeTransferError thalliumfixes$transferError();
}
