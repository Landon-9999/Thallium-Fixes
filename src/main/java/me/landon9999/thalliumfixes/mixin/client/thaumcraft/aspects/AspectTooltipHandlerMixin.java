package me.landon9999.thalliumfixes.mixin.client.thaumcraft.aspects;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.landon9999.thalliumfixes.client.thaumcraft.AspectTooltipPass;
import me.landon9999.thalliumfixes.client.thaumcraft.AspectTooltipPassState;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import thaumcraft.api.aspects.AspectList;

@Pseudo
@Mixin(targets = "com.buuz135.thaumicjei.gui.AspectTooltipHandler", remap = false)
public abstract class AspectTooltipHandlerMixin {
    @ModifyExpressionValue(method = "tooltipEvent(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;substring(II)Ljava/lang/String;"), require = 1, allow = 1)
    private static String thalliumfixes$recordLayout(String padding, @Local(argsOnly = true) ItemTooltipEvent event,
                                                        @Local AspectList aspects) {
        AspectTooltipPass.current().record(event.getItemStack(), event.getToolTip(), padding, aspects);
        return padding;
    }

    @WrapOperation(method = "tooltipEvent(Lnet/minecraftforge/client/event/RenderTooltipEvent$PostBackground;)V",
            at = @At(value = "INVOKE", target = "Lcom/buuz135/thaumicjei/gui/AspectTooltipHandler;renderAspectsInGui(Lnet/minecraft/item/ItemStack;III)V"),
            require = 1, allow = 1)
    private static void thalliumfixes$drawIcons(ItemStack stack, int height, int x, int y,
                                                 Operation<Void> original, @Local(argsOnly = true) RenderTooltipEvent.PostBackground event) {
        AspectTooltipPassState pass = AspectTooltipPass.current();
        pass.startIcons(event);
        try {
            original.call(stack, height, x, y);
        } finally {
            pass.finish(event);
        }
    }

    @WrapOperation(method = "renderAspectsInGui", at = @At(value = "INVOKE",
            target = "Lthaumcraft/common/lib/crafting/ThaumcraftCraftingManager;getObjectTags(Lnet/minecraft/item/ItemStack;)Lthaumcraft/api/aspects/AspectList;"),
            require = 1, allow = 1)
    private static AspectList thalliumfixes$reuseLayout(ItemStack stack, Operation<AspectList> original) {
        AspectList tags = (AspectList) AspectTooltipPass.current().take(stack);
        return tags != null ? tags : original.call(stack);
    }
}
