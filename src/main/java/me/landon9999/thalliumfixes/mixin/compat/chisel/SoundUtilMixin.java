package me.landon9999.thalliumfixes.mixin.compat.chisel;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "team.chisel.common.util.SoundUtil", remap = false)
public abstract class SoundUtilMixin {
    @Inject(method = "playSound(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/math/BlockPos;"
            + "Lnet/minecraft/util/SoundEvent;Lnet/minecraft/util/SoundCategory;)V",
            at = @At("HEAD"), cancellable = true)
    private static void thalliumfixes$skipMissingSound(EntityPlayer player, BlockPos pos, SoundEvent sound,
                                                        SoundCategory category, CallbackInfo ci) {
        if (sound == null) ci.cancel();
    }
}
