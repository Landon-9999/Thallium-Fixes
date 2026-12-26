package me.landon9999.thalliumfixes.client.jei.transfer;

import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiDispenser;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;

public final class TransferInputGuardCheck {
    public static void main(String[] args) {
        TransferInputGuard.Pending guard = new TransferInputGuard.Pending();
        InventoryPlayer player = new InventoryPlayer(null);
        InventoryBasic inventory = new InventoryBasic("Dispenser", false, 9);
        GuiDispenser parent = new GuiDispenser(player, inventory);
        GuiDispenser replacement = new GuiDispenser(player, inventory);
        GuiScreen overlay = new GuiIngameMenu();
        Container original = parent.inventorySlots;

        int first = guard.begin(original);
        guard.screenChanged(overlay, original);
        guard.screenChanged(parent, original);
        if (!guard.blocks(original)) throw new AssertionError("Returning to an unacknowledged transfer unlocked input");

        int second = guard.begin(original);
        guard.screenChanged(overlay, original);
        guard.acknowledge(first);
        if (!guard.blocks(original)) throw new AssertionError("An old acknowledgment unlocked a newer transfer");
        guard.acknowledge(second);
        guard.screenChanged(parent, original);
        if (guard.blocks(original)) throw new AssertionError("An acknowledgment during an overlay was lost");

        guard.begin(original);
        guard.screenChanged(replacement, original);
        guard.screenChanged(parent, original);
        if (guard.blocks(original)) throw new AssertionError("A replacement screen retained the previous guard");

        guard.begin(original);
        guard.screenChanged(overlay, original);
        guard.screenChanged(parent, replacement.inventorySlots);
        if (guard.blocks(original)) throw new AssertionError("A changed open container retained the previous guard");

        guard.begin(original);
        guard.screenChanged(null, original);
        if (guard.blocks(original)) throw new AssertionError("Closing the inventory retained the guard");
    }
}
