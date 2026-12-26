package me.landon9999.thalliumfixes.compat.thaumcraft;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import javax.annotation.Nullable;
import java.util.Set;

public final class AspectRecipes {
    private static final ThreadLocal<AspectRecipes> STARTUP = new ThreadLocal<>();
    private AspectRecipeCandidates<ResourceLocation, Item> index;
    private boolean building;

    private AspectRecipes() { }

    public static void registerItemAspects(Runnable register) {
        AspectRecipes previous = STARTUP.get();
        STARTUP.set(new AspectRecipes());
        try {
            register.run();
        } finally {
            if (previous == null) STARTUP.remove();
            else STARTUP.set(previous);
        }
    }

    @Nullable
    public static AspectRecipeCandidates<ResourceLocation, Item> startupIndex(Set<ResourceLocation> keys) {
        AspectRecipes scope = STARTUP.get();
        if (scope == null || scope.building) return null;
        if (scope.index == null || scope.index.size() != keys.size()) {
            scope.building = true;
            try {
                scope.index = new AspectRecipeCandidates<>(keys.toArray(new ResourceLocation[0]), AspectRecipes::startupOutput);
            } finally {
                scope.building = false;
            }
        }
        return scope.index;
    }

    private static Item startupOutput(ResourceLocation key) {
        IRecipe recipe = CraftingManager.REGISTRY.getObject(key);
        return recipe != null && knownOutput(recipe.getClass()) ? fixedOutput(recipe) : null;
    }

    private static boolean knownOutput(Class<?> type) {
        if (type == ShapedRecipes.class || type == ShapelessRecipes.class
                || type == ShapedOreRecipe.class || type == ShapelessOreRecipe.class) return true;
        switch (type.getName()) {
            case "thaumcraft.api.crafting.ShapedArcaneRecipe":
            case "thaumcraft.api.crafting.ShapelessArcaneRecipe":
            case "crafttweaker.mc1120.recipes.MCRecipeShaped":
            case "crafttweaker.mc1120.recipes.MCRecipeShapeless":
            case "crafttweaker.mc1120.recipes.ShapedRecipeBasic":
            case "crafttweaker.mc1120.recipes.ShapelessRecipeBasic":
            case "crafttweaker.mc1120.recipes.ShapedRecipeAdvanced":
            case "crafttweaker.mc1120.recipes.ShapelessRecipeAdvanced":
            case "crafttweaker.mc1120.recipes.ShapedRecipeOre":
            case "crafttweaker.mc1120.recipes.ShapelessRecipeOre":
            case "crazypants.enderio.base.config.recipes.ShapedRecipe":
            case "crazypants.enderio.base.config.recipes.ShapelessRecipe":
                return true;
            default:
                return false;
        }
    }

    public static Item fixedOutput(ResourceLocation key) {
        return fixedOutput(CraftingManager.REGISTRY.getObject(key));
    }

    private static Item fixedOutput(IRecipe recipe) {
        try {
            if (recipe == null || recipe.isDynamic()) return null;
            ItemStack output = recipe.getRecipeOutput();
            return output == null || output.isEmpty() ? null : output.getItem();
        } catch (RuntimeException unavailableOutput) {
            return null;
        }
    }
}
