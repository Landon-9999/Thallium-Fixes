package me.landon9999.thalliumfixes.mixin.compat.musictriggers;

import me.landon9999.thalliumfixes.compat.musictriggers.PendingAdvancements;
import mods.thecomputerizer.musictriggers.api.data.channel.ChannelHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChannelHelper.class, remap = false)
public abstract class ChannelHelperMixin {
    @Shadow @Final private boolean client;

    @Inject(method = "tickChannels()V", at = @At(value = "INVOKE",
            target = "Lmods/thecomputerizer/musictriggers/api/data/channel/ChannelAPI;tickSlow(Z)V"))
    private void thalliumfixes$beginSelection(CallbackInfo ci) {
        if (client) PendingAdvancements.CLIENT.beginSelection();
    }

    @ModifyConstant(method = "tickChannels()V", constant = @Constant(intValue = 0), allow = 1,
            slice = @Slice(from = @At(value = "INVOKE",
                    target = "Lmods/thecomputerizer/musictriggers/api/data/channel/ChannelHelper;sync()V")))
    private int thalliumfixes$restartSlowTickCounter(int reset) {
        if (client) PendingAdvancements.CLIENT.finishSelection();
        return 1;
    }
}
