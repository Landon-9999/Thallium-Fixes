package me.landon9999.thalliumfixes.mixin.client.jei.thermal;

import cofh.thermalexpansion.plugins.jei.machine.transposer.TransposerRecipeWrapper;
import me.landon9999.thalliumfixes.client.jei.thermal.PackedTransposerRecipe;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IGuiIngredient;
import mezz.jei.api.ingredients.IIngredients;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;

@Pseudo
@Mixin(targets = "cofh.thermalexpansion.plugins.jei.machine.transposer.TransposerRecipeWrapperContainer", remap = false)
public abstract class TransposerRecipeWrapperContainerMixin extends TransposerRecipeWrapper {
    @Unique
    private PackedTransposerRecipe thalliumfixes$alternatives;

    @Unique
    private WeakReference<Map<Integer, ? extends IGuiIngredient<FluidStack>>> thalliumfixes$layoutFluids;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void thalliumfixes$packAlternatives(IGuiHelper guiHelper, ItemStack container, String category,
                                               CallbackInfo callback) {
        thalliumfixes$alternatives = new PackedTransposerRecipe(inputs, outputs, inputFluids, outputFluids);
        inputs = thalliumfixes$alternatives.itemView(true);
        outputs = thalliumfixes$alternatives.itemView(false);
        inputFluids = thalliumfixes$alternatives.fluidView(true);
        outputFluids = thalliumfixes$alternatives.fluidView(false);
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        if (thalliumfixes$alternatives == null) {
            super.getIngredients(ingredients);
            return;
        }
        List<List<ItemStack>> retainedInputs = inputs;
        List<List<ItemStack>> retainedOutputs = outputs;
        List<List<FluidStack>> retainedInputFluids = inputFluids;
        List<List<FluidStack>> retainedOutputFluids = outputFluids;
        PackedTransposerRecipe.Snapshot display = thalliumfixes$alternatives.unpack();
        inputs = display.inputs;
        outputs = display.outputs;
        inputFluids = display.inputFluids;
        outputFluids = display.outputFluids;
        try {
            super.getIngredients(ingredients);
        } finally {
            inputs = retainedInputs;
            outputs = retainedOutputs;
            inputFluids = retainedInputFluids;
            outputFluids = retainedOutputFluids;
        }
    }

    @Override
    public void setGuiFluids(Map<Integer, ? extends IGuiIngredient<FluidStack>> fluids) {
        thalliumfixes$layoutFluids = new WeakReference<>(fluids);
    }

    @Override
    public void drawInfo(Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
        guiFluids = thalliumfixes$layoutFluids == null ? null : thalliumfixes$layoutFluids.get();
        try {
            super.drawInfo(minecraft, recipeWidth, recipeHeight, mouseX, mouseY);
        } finally {
            guiFluids = null;
        }
    }
}
