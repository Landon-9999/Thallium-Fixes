package me.landon9999.thalliumfixes.mixin.client.musictriggers;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.atomic.AtomicBoolean;

@Pseudo
@Mixin(targets = "mods.thecomputerizer.musictriggers.api.data.channel.ChannelHelper", remap = false)
public abstract class ChannelHelperMixin {
    @Shadow @Final private boolean client;

    @Shadow public abstract boolean checkForJukebox();

    @Unique private final AtomicBoolean thalliumfixes$jukeboxScanPending = new AtomicBoolean();
    @Unique private volatile boolean thalliumfixes$jukeboxPlaying;

    @Inject(method = "checkForJukebox()Z", at = @At("HEAD"), cancellable = true)
    private void thalliumfixes$deferJukeboxScan(CallbackInfoReturnable<Boolean> cir) {
        if (!this.client) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.isCallingFromMinecraftThread()) return;

        if (this.thalliumfixes$jukeboxScanPending.compareAndSet(false, true)) {
            minecraft.addScheduledTask(this::thalliumfixes$refreshJukeboxState);
        }
        cir.setReturnValue(this.thalliumfixes$jukeboxPlaying);
    }

    @Unique
    private void thalliumfixes$refreshJukeboxState() {
        try {
            this.thalliumfixes$jukeboxPlaying = this.checkForJukebox();
        } finally {
            this.thalliumfixes$jukeboxScanPending.set(false);
        }
    }
}
