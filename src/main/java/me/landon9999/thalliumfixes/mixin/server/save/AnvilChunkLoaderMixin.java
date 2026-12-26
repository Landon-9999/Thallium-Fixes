package me.landon9999.thalliumfixes.mixin.server.save;

import me.landon9999.thalliumfixes.core.ServerFixesConfig;
import me.landon9999.thalliumfixes.server.save.ChunkSaveQueue;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraft.world.storage.ThreadedFileIOBase;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.util.Map;

@Mixin(AnvilChunkLoader.class)
public abstract class AnvilChunkLoaderMixin implements ChunkSaveQueue.Owner {
    @Shadow @Final private Map<ChunkPos, NBTTagCompound> chunksToSave;
    @Unique private ChunkSaveQueue thalliumFixes$queue;

    @Shadow
    protected abstract void writeChunkData(ChunkPos pos, NBTTagCompound compound) throws IOException;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void thalliumFixes$initializeQueue(CallbackInfo ci) {
        this.thalliumFixes$queue = new ChunkSaveQueue(this.chunksToSave, this::writeChunkData,
                task -> ThreadedFileIOBase.getThreadedIOInstance().queueIO(task), ServerFixesConfig.autosaveChunkBudget);
    }

    @Override
    public ChunkSaveQueue thalliumFixes$chunkSaves() {
        return this.thalliumFixes$queue;
    }

    @Redirect(method = "loadChunk__Async", remap = false, at = @At(value = "INVOKE",
            target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object thalliumFixes$detachPendingChunk(Map<ChunkPos, NBTTagCompound> pending, Object pos) {
        NBTTagCompound snapshot = pending.get(pos);
        return snapshot == null ? null : snapshot.copy();
    }

    @Overwrite
    protected void addChunkToPending(ChunkPos pos, NBTTagCompound compound) {
        this.thalliumFixes$queue.add(pos, compound);
    }

    @Overwrite
    public boolean writeNextIO() {
        return this.thalliumFixes$queue.writeOne();
    }

    @Overwrite
    public void flush() {
        this.thalliumFixes$queue.flush();
    }
}
