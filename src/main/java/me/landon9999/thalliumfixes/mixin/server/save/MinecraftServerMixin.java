package me.landon9999.thalliumfixes.mixin.server.save;

import me.landon9999.thalliumfixes.core.ServerFixesConfig;
import me.landon9999.thalliumfixes.server.save.IncrementalAutosaveManager;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements IncrementalAutosaveManager.Owner {
    @Unique
    private final IncrementalAutosaveManager thalliumFixes$autosaveManager = new IncrementalAutosaveManager();

    @Override
    public IncrementalAutosaveManager thalliumFixes$autosaves() {
        return this.thalliumFixes$autosaveManager;
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/MinecraftServer;saveAllWorlds(Z)V"
            )
    )
    private void thalliumFixes$beginIncrementalAutosave(MinecraftServer server, boolean silent) {
        if (ServerFixesConfig.autosaveChunkBudget == 0) {
            server.saveAllWorlds(silent);
        } else {
            this.thalliumFixes$autosaveManager.begin(server);
        }
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/fml/common/FMLCommonHandler;onPostServerTick()V",
                    remap = false
            )
    )
    private void thalliumFixes$processIncrementalAutosave(CallbackInfo ci) {
        this.thalliumFixes$autosaveManager.tick(
                (MinecraftServer) (Object) this,
                ServerFixesConfig.autosaveChunkBudget
        );
    }

    @Inject(method = "saveAllWorlds", at = @At("HEAD"))
    private void thalliumFixes$clearIncrementalAutosave(boolean silent, CallbackInfo ci) {
        this.thalliumFixes$autosaveManager.clear();
    }

    @Inject(method = "stopServer", at = @At("HEAD"))
    private void thalliumFixes$closeSavedDataWriter(CallbackInfo ci) {
        this.thalliumFixes$autosaveManager.close();
    }
}
