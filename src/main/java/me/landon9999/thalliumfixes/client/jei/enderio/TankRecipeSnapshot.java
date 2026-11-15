package me.landon9999.thalliumfixes.client.jei.enderio;

import me.landon9999.thalliumfixes.client.jei.CompactNbt;
import mezz.jei.api.ingredients.IIngredients;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

import java.util.Collections;

public final class TankRecipeSnapshot {
    private final byte[] data;

    public TankRecipeSnapshot(FluidStack fluidInput, FluidStack fluidOutput, ItemStack itemInput, ItemStack itemOutput) {
        NBTTagCompound recipe = new NBTTagCompound();
        if (itemInput != null) recipe.setTag("i", writeItem(itemInput));
        if (itemOutput != null) recipe.setTag("o", writeItem(itemOutput));
        if (fluidInput != null) recipe.setTag("f", fluidInput.writeToNBT(new NBTTagCompound()));
        if (fluidOutput != null) recipe.setTag("g", fluidOutput.writeToNBT(new NBTTagCompound()));
        data = CompactNbt.encode(recipe);
    }

    public void getIngredients(IIngredients ingredients) {
        NBTTagCompound recipe = read();
        if (recipe.hasKey("i", 10)) {
            ingredients.setInputs(ItemStack.class, Collections.singletonList(readItem(recipe.getCompoundTag("i"))));
        }
        if (recipe.hasKey("f", 10)) {
            ingredients.setInputs(FluidStack.class,
                    Collections.singletonList(FluidStack.loadFluidStackFromNBT(recipe.getCompoundTag("f"))));
        }
        if (recipe.hasKey("o", 10)) ingredients.setOutput(ItemStack.class, readItem(recipe.getCompoundTag("o")));
        if (recipe.hasKey("g", 10)) {
            ingredients.setOutput(FluidStack.class, FluidStack.loadFluidStackFromNBT(recipe.getCompoundTag("g")));
        }
    }

    NBTTagCompound read() {
        return CompactNbt.decode(data);
    }

    private static NBTTagCompound writeItem(ItemStack stack) {
        NBTTagCompound tag = stack.serializeNBT();
        tag.setInteger("Count", stack.getCount());
        tag.setInteger("Damage", stack.getItemDamage());
        tag.setInteger("Animations", stack.getAnimationsToGo());
        return tag;
    }

    static ItemStack readItem(NBTTagCompound tag) {
        ItemStack stack = new ItemStack(Item.getByNameOrId(tag.getString("id")), tag.getInteger("Count"),
                tag.getInteger("Damage"), tag.hasKey("ForgeCaps", 10) ? tag.getCompoundTag("ForgeCaps") : null);
        if (tag.hasKey("tag", 10)) stack.setTagCompound(tag.getCompoundTag("tag"));
        stack.setAnimationsToGo(tag.getInteger("Animations"));
        return stack;
    }
}
