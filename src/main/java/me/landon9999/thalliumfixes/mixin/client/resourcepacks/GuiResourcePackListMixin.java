package me.landon9999.thalliumfixes.mixin.client.resourcepacks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiResourcePackList;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiResourcePackList.class)
public abstract class GuiResourcePackListMixin extends GuiListExtended {
    protected GuiResourcePackListMixin(Minecraft mc, int width, int height, int top, int bottom, int slotHeight) {
        super(mc, width, height, top, bottom, slotHeight);
    }

    @Override
    protected void drawSlot(int index, int x, int y, int height, int mouseX, int mouseY, float partialTicks) {
        if (y > bottom || y + height < top) return;
        super.drawSlot(index, x, y, height, mouseX, mouseY, partialTicks);
    }
}
