package me.landon9999.thalliumfixes.client.jei.forestry;

import me.landon9999.thalliumfixes.client.jei.CompactNbt;
import forestry.factory.recipes.jei.bottler.BottlerRecipeWrapper;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

public final class LazyBottlerRecipeWrapper extends BottlerRecipeWrapper {
    private final Item outputItem;
    private final int outputCount;
    private final int outputDamage;
    private final byte[] outputData;

    public LazyBottlerRecipeWrapper(ItemStack input, FluidStack fluid, ItemStack output, boolean fill) {
        super(input, fluid, null, fill);
        outputItem = output == null ? null : output.getItem();
        outputCount = output == null ? 0 : output.getCount();
        outputDamage = output == null ? 0 : output.getItemDamage();
        if (output == null) {
            outputData = null;
        } else {
            NBTTagCompound data = output.serializeNBT();
            data.removeTag("id");
            data.removeTag("Count");
            data.removeTag("Damage");
            outputData = data.isEmpty() ? null : CompactNbt.encode(data);
        }
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        ItemStack output = createOutput();
        if (output != null) {
            ingredients.setOutput(VanillaTypes.ITEM, output);
        }
        super.getIngredients(ingredients);
    }

    public ItemStack createOutput() {
        if (outputItem == null) {
            return null;
        }
        NBTTagCompound data = outputData == null ? null : CompactNbt.decode(outputData);
        NBTTagCompound capabilities = data != null && data.hasKey("ForgeCaps", 10)
                ? data.getCompoundTag("ForgeCaps") : null;
        ItemStack output = new ItemStack(outputItem, outputCount, outputDamage, capabilities);
        if (data != null && data.hasKey("tag", 10)) {
            output.setTagCompound(data.getCompoundTag("tag"));
        }
        return output;
    }
}
