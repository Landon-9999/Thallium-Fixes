package me.landon9999.thalliumfixes.mixin.client.jei.transfer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Pseudo
@Mixin(targets = "mezz.jei.startup.StackHelper$RequiredIngredient", remap = false)
public interface RequiredIngredientAccessor {
    @Accessor("ingredientIndex")
    int thalliumfixes$getIngredientIndex();

    @Accessor("recipeSlotNumber")
    int thalliumfixes$getRecipeSlotNumber();

    @Accessor("candidateGroups")
    List<CandidateGroupAccessor> thalliumfixes$getCandidateGroups();
}
