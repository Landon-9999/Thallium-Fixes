package me.landon9999.thalliumfixes.client.jei;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLongArray;
import net.minecraft.nbt.NBTTagString;

public final class CompactNbtCheck {
    public static void main(String[] args) {
        NBTTagList strings = new NBTTagList();
        strings.appendTag(new NBTTagString("removed"));
        strings.removeTag(0);
        NBTTagList lists = new NBTTagList();
        lists.appendTag(strings);
        lists.appendTag(new NBTTagList());
        NBTTagList compounds = new NBTTagList();
        compounds.appendTag(new NBTTagCompound());
        compounds.removeTag(0);

        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("history", lists);
        tag.setInteger("Damage", 42);
        NBTTagCompound caps = new NBTTagCompound();
        caps.setTag("slots", compounds);
        caps.setTag("keys", new NBTTagLongArray(new long[]{Long.MIN_VALUE, Long.MAX_VALUE}));
        NBTTagCompound stack = new NBTTagCompound();
        stack.setTag("tag", tag);
        stack.setTag("ForgeCaps", caps);
        stack.setShort("Damage", (short) 65535);
        NBTTagList palette = new NBTTagList();
        palette.appendTag(stack);
        NBTTagCompound recipe = new NBTTagCompound();
        recipe.setTag("items", palette);

        NBTTagCompound expected = recipe.copy();
        byte[] packed = CompactNbt.encode(recipe);
        if (!recipe.equals(expected)) throw new AssertionError("Packing changed the registered ingredient");
        strings.appendTag(new NBTTagString("later"));
        NBTTagCompound decoded = CompactNbt.decode(packed);
        if (!decoded.equals(expected)) throw new AssertionError("Recipe lost empty list types or capability data");
        NBTTagCompound item = decoded.getTagList("items", 10).getCompoundTagAt(0);
        if (RecipeStacks.rawDamage(item) != 65535 || item.getCompoundTag("tag").getInteger("Damage") != 42)
            throw new AssertionError("Raw metadata and NBT durability must remain independent");
    }
}
