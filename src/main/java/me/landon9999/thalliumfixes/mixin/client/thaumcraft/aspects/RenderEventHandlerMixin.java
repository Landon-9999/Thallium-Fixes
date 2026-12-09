package me.landon9999.thalliumfixes.mixin.client.thaumcraft.aspects;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.landon9999.thalliumfixes.client.thaumcraft.AspectTooltipPass;
import me.landon9999.thalliumfixes.client.thaumcraft.AspectTooltipPassState;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.client.lib.events.HudHandler;

@Pseudo
@Mixin(targets = "thaumcraft.client.lib.events.RenderEventHandler", remap = false)
public abstract class RenderEventHandlerMixin {
    @ModifyExpressionValue(method = "tooltipEvent(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;substring(II)Ljava/lang/String;"), require = 1, allow = 1)
    private static String thalliumfixes$recordLayout(String padding, @Local(argsOnly = true) ItemTooltipEvent event,
                                                        @Local AspectList aspects) {
        AspectTooltipPass.current().record(event.getItemStack(), event.getToolTip(), padding, aspects);
        return padding;
    }

    @WrapOperation(method = "tooltipEvent(Lnet/minecraftforge/client/event/RenderTooltipEvent$PostBackground;)V",
            at = @At(value = "INVOKE", target = "Lthaumcraft/client/lib/events/HudHandler;renderAspectsInGui(Lnet/minecraft/client/gui/inventory/GuiContainer;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;III)V"),
            require = 1, allow = 1)
    private static void thalliumfixes$drawIcons(HudHandler hud, GuiContainer gui, EntityPlayer player, ItemStack stack, int height, int x, int y,
                                                 Operation<Void> original, @Local(argsOnly = true) RenderTooltipEvent.PostBackground event) {
        AspectTooltipPassState pass = AspectTooltipPass.current();
        pass.startIcons(event);
        try {
            original.call(hud, gui, player, stack, height, x, y);
        } finally {
            pass.finish(event);
        }
    }
}
