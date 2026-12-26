package me.landon9999.thalliumfixes.mixin.compat.thaumcraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.landon9999.thalliumfixes.compat.thaumcraft.AspectRecipeCandidates;
import me.landon9999.thalliumfixes.compat.thaumcraft.AspectRecipes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Set;

@Pseudo
@Mixin(targets = "thaumcraft.common.lib.crafting.ThaumcraftCraftingManager", remap = false)
public abstract class ThaumcraftCraftingManagerMixin {
    @WrapOperation(method = "generateTagsFromCraftingRecipes", at = @At(value = "INVOKE",
            target = "Ljava/util/Set;iterator()Ljava/util/Iterator;"))
    private static Iterator<ResourceLocation> thalliumfixes$startupRecipes(Set<ResourceLocation> keys,
            Operation<Iterator<ResourceLocation>> original, ItemStack stack, ArrayList<String> history) {
        AspectRecipeCandidates<ResourceLocation, Item> index = AspectRecipes.startupIndex(keys);
        return index != null ? index.forOutput(stack.getItem()) : original.call(keys);
    }
}
