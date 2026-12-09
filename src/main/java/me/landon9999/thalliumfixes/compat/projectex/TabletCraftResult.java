package me.landon9999.thalliumfixes.compat.projectex;

import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;

public final class TabletCraftResult extends InventoryCraftResult {
    private final Runnable refresh;
    private int depth;
    private boolean dirty;

    public TabletCraftResult(Runnable refresh) {
        this.refresh = refresh;
    }

    public void beginTake() {
        flush();
        depth++;
    }

    public void endTake() {
        depth--;
        flush();
    }

    public boolean deferRefresh() {
        if (depth == 0) return false;
        dirty = true;
        return true;
    }

    private void flush() {
        if (!dirty) return;
        dirty = false;
        int savedDepth = depth;
        depth = 0;
        try {
            refresh.run();
        } finally {
            depth = savedDepth;
        }
    }

    @Override public ItemStack getStackInSlot(int index) {
        flush();
        return super.getStackInSlot(index);
    }

    @Override public boolean isEmpty() {
        flush();
        return super.isEmpty();
    }

    @Override public ItemStack decrStackSize(int index, int count) {
        flush();
        return super.decrStackSize(index, count);
    }

    @Override public ItemStack removeStackFromSlot(int index) {
        flush();
        return super.removeStackFromSlot(index);
    }

    @Override public void setInventorySlotContents(int index, ItemStack stack) {
        flush();
        super.setInventorySlotContents(index, stack);
    }

    @Override public void clear() {
        flush();
        super.clear();
    }

    @Override public IRecipe getRecipeUsed() {
        flush();
        return super.getRecipeUsed();
    }

    @Override public void setRecipeUsed(IRecipe recipe) {
        flush();
        super.setRecipeUsed(recipe);
    }
}
