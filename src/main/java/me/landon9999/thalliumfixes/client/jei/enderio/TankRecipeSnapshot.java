package me.landon9999.thalliumfixes.client.jei.enderio;

import me.landon9999.thalliumfixes.client.jei.CompactNbt;
import me.landon9999.thalliumfixes.client.jei.RecipeStacks;
import mezz.jei.api.ingredients.IIngredients;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

import java.util.Collections;

public final class TankRecipeSnapshot {
    private final byte[] data;

    public TankRecipeSnapshot(FluidStack fluidInput, FluidStack fluidOutput, ItemStack itemInput, ItemStack itemOutput) {
        NBTTagCompound recipe = new NBTTagCompound();
        if (itemInput != null) recipe.setTag("i", RecipeStacks.write(itemInput));
        if (itemOutput != null) recipe.setTag("o", RecipeStacks.write(itemOutput));
        if (fluidInput != null) recipe.setTag("f", fluidInput.writeToNBT(new NBTTagCompound()));
        if (fluidOutput != null) recipe.setTag("g", fluidOutput.writeToNBT(new NBTTagCompound()));
        data = CompactNbt.encode(recipe);
    }

    public void getIngredients(IIngredients ingredients) {
        NBTTagCompound recipe = CompactNbt.decode(data);
        if (recipe.hasKey("i", 10)) {
            ingredients.setInputs(ItemStack.class, Collections.singletonList(RecipeStacks.read(recipe.getCompoundTag("i"))));
        }
        if (recipe.hasKey("f", 10)) {
            ingredients.setInputs(FluidStack.class,
                    Collections.singletonList(FluidStack.loadFluidStackFromNBT(recipe.getCompoundTag("f"))));
        }
        if (recipe.hasKey("o", 10)) ingredients.setOutput(ItemStack.class, RecipeStacks.read(recipe.getCompoundTag("o")));
        if (recipe.hasKey("g", 10)) {
            ingredients.setOutput(FluidStack.class, FluidStack.loadFluidStackFromNBT(recipe.getCompoundTag("g")));
        }
    }
}
