package me.landon9999.thalliumfixes.mixin.client.jei.transfer;

import com.llamalad7.mixinextras.sugar.Local;
import me.landon9999.thalliumfixes.client.jei.transfer.IndexedCandidateGroups;
import me.landon9999.thalliumfixes.client.jei.transfer.TransferAssignments;
import mezz.jei.api.gui.IGuiIngredient;
import mezz.jei.startup.StackHelper;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Pseudo
@Mixin(value = StackHelper.class, remap = false)
public abstract class StackHelperMixin {
    @Redirect(method = "getCandidateGroups(Ljava/util/Map;Ljava/util/List;)Ljava/util/List;",
            at = @At(value = "NEW", target = "java/util/ArrayList"), require = 1, allow = 1)
    private ArrayList<Object> thalliumfixes$indexCandidateGroups() {
        return new IndexedCandidateGroups((StackHelper) (Object) this);
    }

    @Redirect(method = "getCandidateGroups(Ljava/util/Map;Ljava/util/List;)Ljava/util/List;",
            at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;", ordinal = 1),
            require = 1, allow = 1)
    private Iterator<Object> thalliumfixes$findCandidateGroup(List<?> groups,
                                                           @Local(ordinal = 0) ItemStack requiredStack) {
        return ((IndexedCandidateGroups) groups).matching(requiredStack);
    }

    @Inject(method = "getMatchingItems(Ljava/util/Map;Ljava/util/Map;)Lmezz/jei/startup/StackHelper$MatchingItemsResult;",
            at = @At(value = "NEW", target = "java/util/HashMap"), cancellable = true, require = 1, allow = 1)
    private void thalliumfixes$assignIngredients(Map<Integer, ItemStack> stacks,
                                                 Map<Integer, ? extends IGuiIngredient<ItemStack>> ingredients,
                                                 CallbackInfoReturnable<StackHelper.MatchingItemsResult> cir,
                                                 @Local(ordinal = 0) List<RequiredIngredientAccessor> required,
                                                 @Local StackHelper.MatchingItemsResult result) {
        if (TransferAssignments.fill(required, stacks, result)) {
            cir.setReturnValue(result);
        }
    }
}
