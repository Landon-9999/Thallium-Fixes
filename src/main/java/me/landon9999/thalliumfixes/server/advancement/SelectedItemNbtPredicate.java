package me.landon9999.thalliumfixes.server.advancement;

import net.minecraft.advancements.critereon.NBTPredicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraftforge.common.util.FakePlayer;

public final class SelectedItemNbtPredicate extends NBTPredicate {
    private final NBTTagCompound selectedItem;

    private SelectedItemNbtPredicate(NBTTagCompound pattern, NBTTagCompound selectedItem) {
        super(pattern);
        this.selectedItem = selectedItem;
    }

    public static NBTPredicate fromParsedTag(NBTTagCompound pattern) {
        if (pattern.getSize() == 1) {
            NBTBase selected = pattern.getTag("SelectedItem");
            if (selected instanceof NBTTagCompound) {
                return new SelectedItemNbtPredicate(pattern, (NBTTagCompound) selected);
            }
        }
        return new NBTPredicate(pattern);
    }

    @Override
    public boolean test(Entity entity) {
        if (entity instanceof EntityPlayer) {
            ItemStack stack = ((EntityPlayer) entity).inventory.getCurrentItem();
            if (!stack.isEmpty()) {
                return matchesSelectedItem(stack.writeToNBT(new NBTTagCompound()));
            }
            if (usesVanillaEmptyHandData(entity.getClass())) {
                return false;
            }
        }
        return super.test(entity);
    }

    boolean matchesSelectedItem(NBTTagCompound serializedStack) {
        return NBTUtil.areNBTEquals(selectedItem, serializedStack, true);
    }

    private static boolean usesVanillaEmptyHandData(Class<?> type) {
        return type == EntityPlayerMP.class || type == FakePlayer.class
                || type.getName().equals("com.buuz135.industrial.utils.IFFakePlayer");
    }
}
