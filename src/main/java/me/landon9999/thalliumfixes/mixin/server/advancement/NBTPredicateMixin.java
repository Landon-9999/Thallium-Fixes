package me.landon9999.thalliumfixes.mixin.server.advancement;

import me.landon9999.thalliumfixes.server.advancement.SelectedItemNbtPredicate;
import net.minecraft.advancements.critereon.NBTPredicate;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(NBTPredicate.class)
public abstract class NBTPredicateMixin {
    @Redirect(method = "deserialize", at = @At(value = "NEW",
            target = "(Lnet/minecraft/nbt/NBTTagCompound;)Lnet/minecraft/advancements/critereon/NBTPredicate;"),
            require = 1, allow = 1)
    private static NBTPredicate thalliumfixes$selectPredicate(NBTTagCompound parsedTag) {
        return SelectedItemNbtPredicate.fromParsedTag(parsedTag);
    }
}
