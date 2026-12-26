package me.landon9999.thalliumfixes.client.jei.transfer;

import me.landon9999.thalliumfixes.network.TransferBarrier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = "thalliumfixes", value = Side.CLIENT)
public final class TransferInputGuard {
    private static final Pending pending = new Pending();

    private TransferInputGuard() {
    }

    public static void begin(Container container) {
        int token = pending.begin(container);
        if (!TransferBarrier.request(container.windowId, token)) acknowledge(token);
    }

    public static boolean blocks(GuiScreen screen) {
        return screen instanceof GuiContainer && pending.blocks(((GuiContainer) screen).inventorySlots);
    }

    public static void acknowledge(int token) {
        pending.acknowledge(token);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGuiOpen(GuiOpenEvent event) {
        if (pending.container == null) return;
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        pending.screenChanged(event.getGui(), player == null ? null : player.openContainer);
    }

    static final class Pending {
        private Container container;
        private int token;

        int begin(Container container) {
            this.container = container;
            return ++token;
        }

        boolean blocks(Container current) {
            return container != null && container == current;
        }

        void screenChanged(GuiScreen screen, Container openContainer) {
            if (screen == null || openContainer != container
                    || (screen instanceof GuiContainer && ((GuiContainer) screen).inventorySlots != container)) {
                container = null;
            }
        }

        void acknowledge(int received) {
            if (token == received) container = null;
        }
    }
}
