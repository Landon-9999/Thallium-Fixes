package me.landon9999.thalliumfixes.mixin.client.thaumcraft.aspects;

import me.landon9999.thalliumfixes.client.thaumcraft.AspectRecipeIndex;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Set;

@Pseudo
@Mixin(targets = "thaumcraft.common.lib.crafting.ThaumcraftCraftingManager", remap = false)
public abstract class ThaumcraftCraftingManagerMixin {
    @Redirect(method = "generateTagsFromCraftingRecipes", at = @At(value = "INVOKE",
        target = "Ljava/util/Set;iterator()Ljava/util/Iterator;"))
    private static Iterator<ResourceLocation> thalliumfixes$matchingRecipes(Set<ResourceLocation> keys,
                                                                           ItemStack stack, ArrayList<String> history) {
        return AspectRecipeIndex.candidates(keys, stack);
    }
}
