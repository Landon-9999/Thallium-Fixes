package me.landon9999.thalliumfixes.mixin.client.thaumcraft.aspects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;
import me.landon9999.thalliumfixes.client.thaumcraft.AspectTooltipPass;
import me.landon9999.thalliumfixes.client.thaumcraft.AspectTooltipPassState;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.fml.client.config.GuiUtils;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = GuiUtils.class, remap = false)
public abstract class GuiUtilsMixin {
    @Inject(method = "drawHoveringText(Lnet/minecraft/item/ItemStack;Ljava/util/List;IIIIILnet/minecraft/client/gui/FontRenderer;)V",
            at = @At("HEAD"), require = 1, allow = 1)
    private static void thalliumfixes$beginDraw(ItemStack stack, List<String> lines, int mouseX, int mouseY,
                                                int width, int height, int maxWidth, FontRenderer font, CallbackInfo ci,
                                                @Share("aspectTicket") LocalLongRef ticket) {
        ticket.set(AspectTooltipPass.current().beginDraw(stack, lines));
    }

    @WrapOperation(method = "drawHoveringText(Lnet/minecraft/item/ItemStack;Ljava/util/List;IIIIILnet/minecraft/client/gui/FontRenderer;)V",
            slice = @Slice(from = @At(value = "NEW", target = "net/minecraftforge/client/event/RenderTooltipEvent$PostBackground"),
                    to = @At(value = "NEW", target = "net/minecraftforge/client/event/RenderTooltipEvent$PostText")),
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/common/eventhandler/EventBus;post(Lnet/minecraftforge/fml/common/eventhandler/Event;)Z"),
            require = 1, allow = 1)
    private static boolean thalliumfixes$postBackground(EventBus bus, Event event, Operation<Boolean> original,
                                                        @Share("aspectTicket") LocalLongRef ticket) {
        RenderTooltipEvent.PostBackground post = (RenderTooltipEvent.PostBackground) event;
        AspectTooltipPassState pass = AspectTooltipPass.current();
        pass.post(ticket.get(), post, post.getStack(), post.getLines());
        try {
            return original.call(bus, post);
        } finally {
            pass.finish(post);
        }
    }
}
