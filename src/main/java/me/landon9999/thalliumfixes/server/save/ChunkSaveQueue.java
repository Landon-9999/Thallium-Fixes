package me.landon9999.thalliumfixes.server.save;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.storage.IThreadedFileIO;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public final class ChunkSaveQueue {
    private static final Logger LOGGER = LogManager.getLogger("Thallium Fixes");
    private final Map<ChunkPos, NBTTagCompound> pending;
    private final ArrayDeque<ChunkPos> ready = new ArrayDeque<>();
    private final Set<ChunkPos> failed = new HashSet<>();
    private final Writer writer;
    private final Consumer<IThreadedFileIO> schedule;
    private final int budget;
    private boolean scheduled;

    public interface Owner {
        ChunkSaveQueue thalliumFixes$chunkSaves();
    }

    public interface Writer {
        void write(ChunkPos pos, NBTTagCompound snapshot) throws IOException;
    }

    public ChunkSaveQueue(Map<ChunkPos, NBTTagCompound> pending, Writer writer, Consumer<IThreadedFileIO> schedule, int budget) {
        this.pending = pending;
        this.writer = writer;
        this.schedule = schedule;
        this.budget = Math.max(1, budget);
    }

    public void add(ChunkPos pos, NBTTagCompound data) {
        NBTTagCompound snapshot = data.copy();
        synchronized (ready) {
            if (pending.put(pos, snapshot) == null || failed.remove(pos)) ready.addLast(pos);
            scheduleIfNeeded();
        }
    }

    private void scheduleIfNeeded() {
        if (scheduled || ready.isEmpty()) return;
        scheduled = true;
        schedule.accept(new IThreadedFileIO() {
            @Override
            public boolean writeNextIO() {
                for (int i = 0; i < budget && writeOne(); i++) {
                }
                synchronized (ready) {
                    scheduled = !ready.isEmpty();
                    return scheduled;
                }
            }
        });
    }

    public void retryFailed() {
        synchronized (ready) {
            ready.addAll(failed);
            failed.clear();
            scheduleIfNeeded();
        }
    }

    public int failureCount() {
        synchronized (ready) {
            return failed.size();
        }
    }

    public synchronized void flush() {
        synchronized (ready) {
            ready.addAll(failed);
            failed.clear();
        }
        while (writeOne()) {
        }
    }

    public synchronized boolean writeOne() {
        ChunkPos pos;
        NBTTagCompound snapshot;
        synchronized (ready) {
            pos = ready.pollFirst();
            if (pos == null) return false;
            snapshot = pending.get(pos);
        }
        Exception failure = null;
        for (int attempt = 1; attempt <= 5; attempt++) {
            try {
                writer.write(pos, snapshot);
                failure = null;
                break;
            } catch (IOException | RuntimeException e) {
                failure = e;
                if (attempt == 5) break;
                try {
                    Thread.sleep(10);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        synchronized (ready) {
            if (pending.get(pos) != snapshot) ready.addLast(pos);
            else if (failure == null) pending.remove(pos);
            else failed.add(pos);
        }
        if (failure != null) LOGGER.error("Chunk {} could not be saved; keeping the latest snapshot pending", pos, failure);
        return true;
    }
}
