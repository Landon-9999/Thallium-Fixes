package me.landon9999.thalliumfixes.mixin.client.jei.search;

import it.unimi.dsi.fastutil.ints.IntList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "mezz.jei.suffixtree.Node", remap = false)
public abstract class NodeMixin {
    @Redirect(method = "contains(I)Z", at = @At(value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/ints/IntList;contains(I)Z"), require = 0, allow = 1)
    private boolean thalliumfixes$containsIndex(IntList indices, int index) {
        int size = indices.size();
        if (size == 0) return false;
        int last = indices.getInt(size - 1);
        return last == index || (index < last && indices.contains(index));
    }
}
