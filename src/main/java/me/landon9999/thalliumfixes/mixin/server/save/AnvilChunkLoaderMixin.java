package me.landon9999.thalliumfixes.mixin.server.save;

import me.landon9999.thalliumfixes.server.save.QueuedChunk;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.storage.IThreadedFileIO;
import net.minecraft.world.storage.ThreadedFileIOBase;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.*;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

@Mixin(AnvilChunkLoader.class)
public abstract class AnvilChunkLoaderMixin implements IChunkLoader, IThreadedFileIO {
    @Shadow
    @Final
    private static Logger LOGGER;
    @Unique
    private final ConcurrentLinkedQueue<QueuedChunk> thalliumFixes$queue = new ConcurrentLinkedQueue<>();
    @Unique
    private final Object thalliumFixes$lock = new Object();
    @Shadow
    @Final
    public File chunkSaveLocation;
    @Shadow
    @Final
    private Map<ChunkPos, NBTTagCompound> chunksToSave;

    @Shadow
    protected abstract void writeChunkData(ChunkPos pos, NBTTagCompound compound) throws IOException;

    @Overwrite
    protected void addChunkToPending(ChunkPos pos, NBTTagCompound compound) {
        synchronized (this.thalliumFixes$lock) {
            this.chunksToSave.put(pos, compound);
        }
        this.thalliumFixes$queue.add(new QueuedChunk(pos, compound));
        ThreadedFileIOBase.getThreadedIOInstance().queueIO(this);
    }

    @Overwrite
    public boolean writeNextIO() {
        return this.thalliumFixes$processSaveQueueEntry(false);
    }

    @Overwrite
    public void flush() {
        while (this.thalliumFixes$processSaveQueueEntry(true)) {
        }
    }

    @Unique
    private synchronized boolean thalliumFixes$processSaveQueueEntry(boolean logCompletion) {
        QueuedChunk queuedChunk = this.thalliumFixes$queue.poll();
        if (queuedChunk == null) {
            if (logCompletion) {
                LOGGER.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", this.chunkSaveLocation.getName());
            }
            return false;
        }

        ChunkPos pos = queuedChunk.pos;
        NBTTagCompound compound = queuedChunk.compound;
        int attempts = 0;
        Exception lastException = null;
        while (attempts++ < 5) {
            try {
                this.writeChunkData(pos, compound);
                lastException = null;
                break;
            } catch (Exception e) {
                lastException = e;
            }
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                LOGGER.error(e);
            }
        }
        if (lastException != null) {
            LOGGER.error("Failed to save chunk", lastException);
        }
        synchronized (this.thalliumFixes$lock) {
            if (this.chunksToSave.get(pos) == queuedChunk.compound) {
                this.chunksToSave.remove(pos);
            }
        }
        return true;
    }
}
