package me.landon9999.thalliumfixes.mixin.client.thaumcraft.aspects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.landon9999.thalliumfixes.client.thaumcraft.AspectTooltipPass;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import thaumcraft.api.aspects.AspectList;

@Pseudo
@Mixin(targets = "thaumcraft.client.lib.events.HudHandler", remap = false)
public abstract class HudHandlerMixin {
    @WrapOperation(method = "renderAspectsInGui", at = @At(value = "INVOKE",
            target = "Lthaumcraft/common/lib/crafting/ThaumcraftCraftingManager;getObjectTags(Lnet/minecraft/item/ItemStack;)Lthaumcraft/api/aspects/AspectList;"),
            require = 1, allow = 1)
    private AspectList thalliumfixes$reuseLayout(ItemStack stack, Operation<AspectList> original) {
        AspectList tags = (AspectList) AspectTooltipPass.current().take(stack);
        return tags != null ? tags : original.call(stack);
    }
}
