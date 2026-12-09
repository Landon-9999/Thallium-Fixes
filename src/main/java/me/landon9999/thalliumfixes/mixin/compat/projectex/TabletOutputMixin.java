package me.landon9999.thalliumfixes.mixin.compat.projectex;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.landon9999.thalliumfixes.compat.projectex.TabletCraftResult;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.latmod.mods.projectex.gui.ContainerArcaneTablet", remap = false)
public abstract class TabletOutputMixin extends Container {
    @Shadow @Final public InventoryCrafting craftMatrix;
    @Shadow @Final public InventoryCraftResult craftResult;

    @Redirect(method = "<init>", at = @At(value = "NEW", target = "net/minecraft/inventory/InventoryCraftResult"), require = 1, allow = 1)
    private InventoryCraftResult thalliumfixes$createResult(EntityPlayer player) {
        return new TabletCraftResult(() -> slotChangedCraftingGrid(player.world, player, craftMatrix, craftResult));
    }

    @WrapWithCondition(method = {"onCraftMatrixChanged", "func_75130_a"}, at = {
            @At(value = "INVOKE", target = "Lcom/latmod/mods/projectex/gui/ContainerArcaneTablet;slotChangedCraftingGrid(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraft/inventory/InventoryCraftResult;)V"),
            @At(value = "INVOKE", target = "Lcom/latmod/mods/projectex/gui/ContainerArcaneTablet;func_192389_a(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraft/inventory/InventoryCraftResult;)V")
    }, require = 1, allow = 1)
    private boolean thalliumfixes$needResultNow(@Coerce Container owner, World world, EntityPlayer player,
                                                 InventoryCrafting matrix, InventoryCraftResult result) {
        return !((TabletCraftResult) result).deferRefresh();
    }

    @WrapOperation(method = {"transferStackInSlot", "func_82846_b"}, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/inventory/Slot;onTake(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/ItemStack;"),
            @At(value = "INVOKE", target = "Lnet/minecraft/inventory/Slot;func_190901_a(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/ItemStack;")
    }, require = 1, allow = 1)
    private ItemStack thalliumfixes$takeOnce(Slot slot, EntityPlayer player, ItemStack stack, Operation<ItemStack> take) {
        TabletCraftResult result = (TabletCraftResult) craftResult;
        result.beginTake();
        try {
            return take.call(slot, player, stack);
        } finally {
            result.endTake();
        }
    }
}
