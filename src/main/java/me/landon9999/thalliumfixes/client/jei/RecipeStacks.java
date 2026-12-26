package me.landon9999.thalliumfixes.client.jei;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public final class RecipeStacks {
    private RecipeStacks() {
    }

    public static NBTTagCompound write(ItemStack stack) {
        NBTTagCompound data = stack.serializeNBT();
        int count = stack.getCount();
        if (count != data.getByte("Count")) data.setInteger("Count", count);
        int animations = stack.getAnimationsToGo();
        if (animations != 0) data.setInteger("Animations", animations);
        return data;
    }

    public static int rawDamage(NBTTagCompound data) {
        return Short.toUnsignedInt(data.getShort("Damage"));
    }

    public static ItemStack read(NBTTagCompound data) {
        return create(Item.getByNameOrId(data.getString("id")), data.getInteger("Count"), rawDamage(data), data);
    }

    public static ItemStack create(Item item, int count, int damage, NBTTagCompound data) {
        NBTTagCompound capabilities = data != null && data.hasKey("ForgeCaps", 10)
                ? data.getCompoundTag("ForgeCaps") : null;
        ItemStack stack = new ItemStack(item, count, damage, capabilities);
        if (data != null) {
            if (data.hasKey("tag", 10)) stack.setTagCompound(data.getCompoundTag("tag"));
            stack.setAnimationsToGo(data.getInteger("Animations"));
        }
        return stack;
    }
}
