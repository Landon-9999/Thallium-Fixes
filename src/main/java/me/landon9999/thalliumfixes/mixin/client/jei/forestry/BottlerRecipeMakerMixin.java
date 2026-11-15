package me.landon9999.thalliumfixes.mixin.client.jei.forestry;

import me.landon9999.thalliumfixes.client.jei.forestry.LazyBottlerRecipeWrapper;
import forestry.factory.recipes.jei.bottler.BottlerRecipeWrapper;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "forestry.factory.recipes.jei.bottler.BottlerRecipeMaker", remap = false)
public abstract class BottlerRecipeMakerMixin {
    @Redirect(method = "getBottlerRecipes", at = @At(value = "NEW",
            target = "(Lnet/minecraft/item/ItemStack;Lnet/minecraftforge/fluids/FluidStack;Lnet/minecraft/item/ItemStack;Z)Lforestry/factory/recipes/jei/bottler/BottlerRecipeWrapper;"),
            require = 2, allow = 2)
    private static BottlerRecipeWrapper thalliumfixes$packProduct(ItemStack input, FluidStack fluid,
                                                               ItemStack output, boolean fill) {
        return new LazyBottlerRecipeWrapper(input, fluid, output, fill);
    }
}
