package me.landon9999.thalliumfixes.mixin.compat.projectex;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.latmod.mods.projectex.gui.ContainerArcaneTablet", remap = false)
public abstract class ContainerArcaneTabletMixin {
    @Shadow @Final public InventoryCrafting craftMatrix;

    @ModifyConstant(method = "onRecipeTransfer", constant = @Constant(intValue = 63))
    private int thalliumfixes$stopAfterStalledPass(int repeatLimit, @Share("previousCount") LocalIntRef previousCount) {
        int count = 0;
        for (int i = 0, size = craftMatrix.getSizeInventory(); i < size; i++) {
            count += craftMatrix.getStackInSlot(i).getCount();
        }
        if (count == previousCount.get()) return 0;
        previousCount.set(count);
        return repeatLimit;
    }

    @Inject(method = {"transferFromInventory", "transferFromTablet"}, at = @At("HEAD"), cancellable = true)
    private void thalliumfixes$skipFullSlot(int slot, ItemStack[] possibilities, CallbackInfoReturnable<Boolean> cir) {
        ItemStack stack = craftMatrix.getStackInSlot(slot);
        if (!stack.isEmpty() && stack.getCount() >= stack.getMaxStackSize()) cir.setReturnValue(false);
    }

    @ModifyArg(method = "transferFromInventory", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lcom/latmod/mods/projectex/ProjectEXUtils;fixOutput(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/ItemStack;"))
    private ItemStack thalliumfixes$filterInventoryCandidate(ItemStack candidate, @Local(ordinal = 1) ItemStack required) {
        return required.isEmpty() || candidate.getItem() == required.getItem() ? candidate : ItemStack.EMPTY;
    }
}
