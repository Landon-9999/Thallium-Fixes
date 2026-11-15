package me.landon9999.thalliumfixes.mixin.client.jei.enderio;

import me.landon9999.thalliumfixes.client.jei.enderio.TankRecipeSnapshot;
import mezz.jei.api.ingredients.IIngredients;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "crazypants.enderio.machines.integration.jei.TankRecipeCategory$TankRecipeWrapperSimple", remap = false)
public abstract class TankRecipeWrapperSimpleMixin {
    @Shadow @Final @Mutable private FluidStack fluidInput;
    @Shadow @Final @Mutable private FluidStack fluidOutput;
    @Shadow @Final @Mutable private ItemStack itemInput;
    @Shadow @Final @Mutable private ItemStack itemOutput;
    @Unique private TankRecipeSnapshot thalliumfixes$snapshot;

    @Inject(method = "<init>(Lnet/minecraftforge/fluids/FluidStack;Lnet/minecraftforge/fluids/FluidStack;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)V",
            at = @At("RETURN"), require = 1)
    private void thalliumfixes$packIngredients(FluidStack inputFluid, FluidStack outputFluid,
                                             ItemStack inputItem, ItemStack outputItem, CallbackInfo ci) {
        thalliumfixes$snapshot = new TankRecipeSnapshot(fluidInput, fluidOutput, itemInput, itemOutput);
        fluidInput = null;
        fluidOutput = null;
        itemInput = null;
        itemOutput = null;
    }

    @Inject(method = "getIngredients(Lmezz/jei/api/ingredients/IIngredients;)V", at = @At("HEAD"), cancellable = true,
            require = 1)
    private void thalliumfixes$materializeIngredients(IIngredients ingredients, CallbackInfo ci) {
        thalliumfixes$snapshot.getIngredients(ingredients);
        ci.cancel();
    }
}
