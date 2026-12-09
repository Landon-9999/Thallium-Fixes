package me.landon9999.thalliumfixes.mixin.compat.projectex;

import me.landon9999.thalliumfixes.compat.projectex.TabletCraftResult;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class TabletCraftResultCheck {
    private final ItemStack first = new ItemStack((Item) null);
    private final ItemStack changed = new ItemStack((Item) null);
    private final TabletCraftResult result = new TabletCraftResult(this::refresh);
    private ItemStack next = first;
    private int scans;

    public static void main(String[] args) {
        new TabletCraftResultCheck().check();
    }

    private void refresh() {
        scans++;
        result.setInventorySlotContents(0, next);
    }

    private void matrixChanged(ItemStack output) {
        next = output;
        if (!result.deferRefresh()) refresh();
    }

    private void check() {
        matrixChanged(first);
        for (int craft = 0; craft < 3; craft++) {
            result.beginTake();
            for (int slot = 0; slot < 8; slot++) matrixChanged(ItemStack.EMPTY);
            matrixChanged(craft == 2 ? ItemStack.EMPTY : changed);
            result.endTake();
            if (scans != 2 + craft || result.getStackInSlot(0) != next)
                throw new AssertionError("A quick move must publish just the completed grid, even on its final craft");
        }

        result.beginTake();
        matrixChanged(first);
        matrixChanged(changed);
        if (result.removeStackFromSlot(0) != changed || result.getStackInSlot(0) != ItemStack.EMPTY)
            throw new AssertionError("A hook consuming the output must see the current grid");
        matrixChanged(first);
        result.beginTake();
        if (result.getStackInSlot(0) != first) throw new AssertionError("Nested take saw stale output");
        matrixChanged(ItemStack.EMPTY);
        result.endTake();
        matrixChanged(changed);
        result.setInventorySlotContents(0, first);
        result.endTake();
        if (result.getStackInSlot(0) != first) throw new AssertionError("Deferred refresh overwrote a later slot write");
        matrixChanged(changed);
        if (result.getStackInSlot(0) != changed || result.deferRefresh())
            throw new AssertionError("An ordinary edit remained batched after crafting");
    }
}
