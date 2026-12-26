package me.landon9999.thalliumfixes.mixin.server.save;

import me.landon9999.thalliumfixes.core.ServerFixesConfig;
import me.landon9999.thalliumfixes.server.save.AsyncSavedDataWriter;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements AsyncSavedDataWriter.Owner {
    @Unique
    private final AsyncSavedDataWriter thalliumFixes$writer = new AsyncSavedDataWriter();

    @Override
    public AsyncSavedDataWriter thalliumFixes$savedDataWriter() {
        return this.thalliumFixes$writer;
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;saveAllWorlds(Z)V"))
    private void thalliumFixes$snapshotWorlds(MinecraftServer server, boolean silent) {
        if (ServerFixesConfig.autosaveChunkBudget == 0) {
            server.saveAllWorlds(silent);
            return;
        }
        this.thalliumFixes$writer.flush();
        AsyncSavedDataWriter previous = AsyncSavedDataWriter.current();
        AsyncSavedDataWriter.setCurrent(this.thalliumFixes$writer);
        try {
            server.saveAllWorlds(silent);
        } finally {
            AsyncSavedDataWriter.setCurrent(previous);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void thalliumFixes$collectWrites(CallbackInfo ci) {
        this.thalliumFixes$writer.tick();
    }

    @Inject(method = "stopServer", at = @At("HEAD"))
    private void thalliumFixes$closeSavedDataWriter(CallbackInfo ci) {
        this.thalliumFixes$writer.close();
    }
}
