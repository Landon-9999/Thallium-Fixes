package me.landon9999.thalliumfixes.mixin.compat.projecte;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import me.landon9999.thalliumfixes.compat.projecte.KnowledgeIndex;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

@Pseudo
@Mixin(targets = "moze_intel.projecte.playerData.Transmutation", remap = false)
public abstract class TransmutationMixin {
    @ModifyArg(method = "cacheFullKnowledge()V", index = 0, at = @At(value = "INVOKE",
            target = "Lmoze_intel/projecte/utils/ItemHelper;containsItemStack(Ljava/util/List;Lnet/minecraft/item/ItemStack;)Z"))
    private static List<ItemStack> thalliumfixes$knowledgeByItem(List<ItemStack> knowledge, ItemStack candidate,
            @Share("knowledgeIndex") LocalRef<KnowledgeIndex<Item, ItemStack>> shared) {
        KnowledgeIndex<Item, ItemStack> index = shared.get();
        if (index == null) {
            index = new KnowledgeIndex<>(ItemStack::getItem);
            shared.set(index);
        }
        return index.candidates(knowledge, candidate);
    }
}
