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
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.function.Function;

public final class AsyncSavedDataWriter implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger("Thallium Fixes");
    private static final ThreadLocal<AsyncSavedDataWriter> CURRENT = new ThreadLocal<>();
    private final ArrayDeque<Write> writes = new ArrayDeque<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Thallium-Saved-Data-IO");
        thread.setDaemon(true);
        return thread;
    });

    public interface Owner {
        AsyncSavedDataWriter thalliumFixes$savedDataWriter();
    }

    public static final class Storage {
        private final List<WorldSavedData> entries;
        private final Function<String, File> fileForName;

        public Storage(List<WorldSavedData> entries, Function<String, File> fileForName) {
            this.entries = entries;
            this.fileForName = fileForName;
        }
    }

    private static final class Write extends FutureTask<Void> {
        final WorldSavedData data;
        final File file;

        Write(WorldSavedData data, File file, NBTTagCompound snapshot) {
            super(() -> {
                write(file.toPath(), snapshot);
                return null;
            });
            this.data = data;
            this.file = file;
        }
    }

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

    public synchronized void save(Storage storage) {
        for (int i = 0; i < storage.entries.size(); i++) {
            WorldSavedData data = storage.entries.get(i);
            if (!data.isDirty()) continue;
            try {
                File file = storage.fileForName.apply(data.mapName);
                if (file != null) {
                    NBTTagCompound snapshot = new NBTTagCompound();
                    snapshot.setTag("data", data.writeToNBT(new NBTTagCompound()).copy());
                    Write task = new Write(data, file, snapshot);
                    this.executor.execute(task);
                    this.writes.addLast(task);
                }
                data.setDirty(false);
            } catch (Exception e) {
                LOGGER.error("Failed to save world data {}", data.mapName, e);
            }
        }
    }

    public synchronized void tick() {
        this.collect(null);
    }

    private void collect(Write through) {
        boolean interrupted = false;
        try {
            while (!this.writes.isEmpty()) {
                Write task = this.writes.getFirst();
                if (through == null && !task.isDone()) break;
                try {
                    task.get();
                } catch (InterruptedException e) {
                    interrupted = true;
                    continue;
                } catch (ExecutionException e) {
                    task.data.markDirty();
                    LOGGER.error("Failed to save world data to {}", task.file, e.getCause());
                }
                this.writes.removeFirst();
                if (task == through) break;
            }
        } finally {
            if (interrupted) Thread.currentThread().interrupt();
        }
    }

    public synchronized void beforeLoad(Storage storage, String name) {
        for (Iterator<Write> it = this.writes.descendingIterator(); it.hasNext();) {
            Write task = it.next();
            if (task.data.mapName.equals(name) && task.file.equals(storage.fileForName.apply(name))) {
                this.collect(task);
                return;
            }
        }
    }

    public synchronized void flush() {
        this.collect(this.writes.peekLast());
    }

    @Override
    public synchronized void close() {
        this.flush();
        this.executor.shutdown();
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
