package me.landon9999.thalliumfixes.server.save;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.WorldSavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class AsyncSavedDataWriter implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger("Thallium Fixes");
    private static final ThreadLocal<AsyncSavedDataWriter> CURRENT = new ThreadLocal<>();
    private final ConcurrentLinkedQueue<WorldSavedData> failedSaves = new ConcurrentLinkedQueue<>();
    private final ThreadPoolExecutor executor = new ThreadPoolExecutor(
            1, 1, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(16), task -> {
                Thread thread = new Thread(task, "Thallium-Saved-Data-IO");
                thread.setDaemon(true);
                return thread;
            }, (task, executor) -> {
                if (executor.isShutdown()) {
                    throw new RejectedExecutionException("Saved-data writer is closed");
                }
                boolean interrupted = false;
                try {
                    while (true) {
                        try {
                            executor.getQueue().put(task);
                            return;
                        } catch (InterruptedException e) {
                            interrupted = true;
                        }
                    }
                } finally {
                    if (interrupted) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
    private boolean submitted;

    public static AsyncSavedDataWriter current() {
        return CURRENT.get();
    }

    public static void setCurrent(AsyncSavedDataWriter writer) {
        if (writer == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(writer);
        }
    }

    public synchronized void save(File file, WorldSavedData data) {
        if (this.executor.isShutdown()) {
            throw new RejectedExecutionException("Saved-data writer is closed");
        }
        NBTTagCompound snapshot = new NBTTagCompound();
        snapshot.setTag("data", data.writeToNBT(new NBTTagCompound()).copy());
        this.executor.execute(() -> {
            try {
                write(file.toPath(), snapshot);
            } catch (Exception e) {
                this.failedSaves.add(data);
                LOGGER.error("Failed to save world data to {}", file, e);
            }
        });
        this.submitted = true;
    }

    public void processFailures() {
        WorldSavedData data;
        while ((data = this.failedSaves.poll()) != null) {
            data.markDirty();
        }
    }

    public synchronized void flush() {
        if (this.submitted && !this.executor.isShutdown()) {
            Future<?> barrier = this.executor.submit(() -> {});
            boolean interrupted = false;
            try {
                while (true) {
                    try {
                        barrier.get();
                        break;
                    } catch (InterruptedException e) {
                        interrupted = true;
                    } catch (ExecutionException e) {
                        throw new IllegalStateException("Failed to drain saved-data writes", e.getCause());
                    }
                }
            } finally {
                if (interrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        this.processFailures();
    }

    @Override
    public synchronized void close() {
        this.executor.shutdown();
        boolean interrupted = false;
        try {
            while (true) {
                try {
                    if (this.executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS)) {
                        break;
                    }
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }
        } finally {
            this.processFailures();
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void write(Path target, NBTTagCompound snapshot) throws IOException {
        Path temporary = Files.createTempFile(target.toAbsolutePath().getParent(), "thallium-", ".dat");
        try {
            try (OutputStream output = Files.newOutputStream(temporary)) {
                CompressedStreamTools.writeCompressed(snapshot, output);
            }
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
