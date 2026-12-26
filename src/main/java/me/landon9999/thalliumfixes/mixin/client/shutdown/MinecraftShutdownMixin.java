package me.landon9999.thalliumfixes.mixin.client.shutdown;

import me.landon9999.thalliumfixes.client.shutdown.IntegratedServerShutdown;
import net.minecraft.client.Minecraft;
import net.minecraft.server.integrated.IntegratedServer;
import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.TimeUnit;

@Mixin(Minecraft.class)
public abstract class MinecraftShutdownMixin {
    @Inject(method = "stopIntegratedServer", at = @At("HEAD"), cancellable = true)
    private static void thalliumFixes$stopIntegratedServer(CallbackInfo ci) {
        Minecraft client = Minecraft.getMinecraft();
        if (client == null) return;
        IntegratedServer server = client.getIntegratedServer();
        if (server == null) return;
        ci.cancel();
        if (!((IntegratedServerShutdown) server).awaitShutdown(30, TimeUnit.SECONDS)) {
            LogManager.getLogger("Thallium Fixes").warn("Integrated server did not stop within 30 seconds; world save may be incomplete");
        }
    }
}
