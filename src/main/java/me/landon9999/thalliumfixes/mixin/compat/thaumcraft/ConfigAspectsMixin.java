package me.landon9999.thalliumfixes.mixin.compat.thaumcraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.landon9999.thalliumfixes.compat.thaumcraft.AspectRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "thaumcraft.common.config.ConfigAspects", remap = false)
public abstract class ConfigAspectsMixin {
    @WrapOperation(method = "postInit", at = @At(value = "INVOKE",
            target = "Lthaumcraft/common/config/ConfigAspects;registerItemAspects()V"))
    private static void thalliumfixes$indexItemAspects(Operation<Void> original) {
        AspectRecipes.registerItemAspects(() -> original.call());
    }
}
