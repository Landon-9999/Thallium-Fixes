package me.landon9999.thalliumfixes.mixin.compat.distanthorizons;

import com.seibel.distanthorizons.core.api.internal.chunkUpdating.ChunkPosQueue;
import com.seibel.distanthorizons.core.api.internal.chunkUpdating.ChunkUpdateData;
import com.seibel.distanthorizons.core.api.internal.chunkUpdating.ChunkUpdateQueueManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.TimeUnit;

@Mixin(value = ChunkUpdateQueueManager.class, remap = false)
public abstract class ChunkUpdateQueueManagerMixin {
    @Shadow @Final private static long UPDATE_DEBOUNCE_NANOS;
    @Shadow @Final private Object queueThreadNotifier;
    @Shadow @Final public ChunkPosQueue updateQueue;
    @Shadow @Final public ChunkPosQueue preUpdateQueue;
    @Unique private volatile boolean thalliumfixes$waiting;

    @Inject(method = "runQueueingLoop", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lcom/seibel/distanthorizons/core/api/internal/chunkUpdating/ChunkUpdateQueueManager;processQueue()V"))
    private void thalliumfixes$awaitReadyChunk(CallbackInfo ci) throws InterruptedException {
        if (!preUpdateQueue.isEmpty() || updateQueue.isEmpty()) return;
        synchronized (queueThreadNotifier) {
            thalliumfixes$waiting = true;
            try {
                if (!preUpdateQueue.isEmpty()) return;
                ChunkUpdateData next = updateQueue.peekClosest();
                if (next == null) return;
                long remaining = UPDATE_DEBOUNCE_NANOS - (System.nanoTime() - next.firstQueuedNanoTime);
                if (remaining > 0) {
                    TimeUnit.NANOSECONDS.timedWait(queueThreadNotifier, Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(50)));
                }
            } finally {
                thalliumfixes$waiting = false;
            }
        }
    }

    @Inject(method = {"setCenter", "clear"}, at = @At("RETURN"))
    private void thalliumfixes$wakeOnPriorityChange(CallbackInfo ci) {
        if (!thalliumfixes$waiting) return;
        synchronized (queueThreadNotifier) {
            queueThreadNotifier.notifyAll();
        }
    }

    @Redirect(method = "runQueueingLoop", at = @At(value = "INVOKE", target = "Ljava/lang/Object;wait()V"))
    private void thalliumfixes$waitIfStillEmpty(Object notifier) throws InterruptedException {
        if (preUpdateQueue.isEmpty() && updateQueue.isEmpty()) notifier.wait();
    }
}
