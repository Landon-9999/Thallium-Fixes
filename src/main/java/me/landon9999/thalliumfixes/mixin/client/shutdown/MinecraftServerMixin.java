package me.landon9999.thalliumfixes.mixin.client.shutdown;

import me.landon9999.thalliumfixes.client.shutdown.IntegratedServerShutdown;
import net.minecraft.server.MinecraftServer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements IntegratedServerShutdown {
    @Shadow private Thread serverThread;
    @Shadow private boolean serverRunning;
    @Unique private volatile boolean thalliumfixes$shutdownRequested;

    @Override
    public Thread thalliumfixes$requestShutdown() {
        thalliumfixes$shutdownRequested = true;
        return serverThread;
    }

    @Inject(method = "run()V", remap = false, at = @At(value = "FIELD", remap = true, opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/server/MinecraftServer;serverRunning:Z"))
    private void thalliumfixes$checkShutdown(CallbackInfo ci) {
        if (thalliumfixes$shutdownRequested) serverRunning = false;
    }
}
