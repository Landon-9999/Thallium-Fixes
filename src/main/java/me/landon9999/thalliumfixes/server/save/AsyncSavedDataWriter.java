package me.landon9999.thalliumfixes.server.save;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.MapStorage;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public final class AsyncSavedDataWriter implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger("Thallium Fixes");
    private static final ThreadLocal<AsyncSavedDataWriter> CURRENT = new ThreadLocal<>();
    private static final int CAPACITY = 16;
    private final ArrayDeque<Write> writes = new ArrayDeque<>(CAPACITY);
    private final LinkedHashSet<Storage> deferred = new LinkedHashSet<>();
    private final ThreadPoolExecutor executor = new ThreadPoolExecutor(
            1, 1, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(CAPACITY), task -> {
                Thread thread = new Thread(task, "Thallium-Saved-Data-IO");
                thread.setDaemon(true);
                return thread;
            });

    public static final class Storage {
        private final MapStorage owner;
        private final List<WorldSavedData> entries;
        private final Function<String, File> fileForName;
        private int cursor;

        public Storage(MapStorage owner, List<WorldSavedData> entries, Function<String, File> fileForName) {
            this.owner = owner;
            this.entries = entries;
            this.fileForName = fileForName;
        }
    }

    private static final class Write extends FutureTask<Void> {
        final Storage storage;
        final WorldSavedData data;
        final File file;

        Write(Storage storage, WorldSavedData data, File file, NBTTagCompound snapshot) {
            super(() -> {
                write(file.toPath(), snapshot);
                return null;
            });
            this.storage = storage;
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
        if (!this.deferred.contains(storage)) {
            this.visit(storage, false);
        }
    }

    public synchronized void tick() {
        this.collect(null);
        for (int left = this.deferred.size(); left > 0 && this.writes.size() < CAPACITY; left--) {
            Iterator<Storage> it = this.deferred.iterator();
            Storage next = it.next();
            it.remove();
            this.visit(next, false);
        }
    }

    private void visit(Storage storage, boolean synchronous) {
        boolean failed = false;
        for (int left = storage.entries.size(); left > 0 && !storage.entries.isEmpty(); left--) {
            if (storage.cursor >= storage.entries.size()) storage.cursor = 0;
            WorldSavedData data = storage.entries.get(storage.cursor);
            if (data.isDirty()) {
                if (!synchronous && this.writes.size() == CAPACITY) {
                    this.deferred.add(storage);
                    return;
                }
                try {
                    File file = storage.fileForName.apply(data.mapName);
                    if (file != null) {
                        NBTTagCompound snapshot = new NBTTagCompound();
                        NBTTagCompound value = data.writeToNBT(new NBTTagCompound());
                        snapshot.setTag("data", synchronous ? value : value.copy());
                        if (synchronous) {
                            write(file.toPath(), snapshot);
                        } else {
                            Write task = new Write(storage, data, file, snapshot);
                            this.executor.execute(task);
                            this.writes.addLast(task);
                        }
                    }
                    data.setDirty(false);
                } catch (Exception e) {
                    LOGGER.error("Failed to save world data {}", data.mapName, e);
                    failed = true;
                }
            }
            storage.cursor++;
        }
        storage.cursor = 0;
        if (failed && !synchronous) this.deferred.add(storage);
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
                    this.deferred.add(task.storage);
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

    synchronized void unload(MapStorage owner) {
        boolean pending = false;
        for (Storage storage : this.deferred) {
            if (storage.owner == owner) {
                pending = true;
                break;
            }
        }
        if (!pending) {
            for (Write task : this.writes) {
                if (task.storage.owner == owner) {
                    pending = true;
                    break;
                }
            }
        }
        if (!pending) return;
        this.collect(this.writes.peekLast());
        for (Iterator<Storage> it = this.deferred.iterator(); it.hasNext();) {
            Storage storage = it.next();
            if (storage.owner == owner) {
                it.remove();
                this.visit(storage, true);
            }
        }
    }

    public synchronized void flush() {
        this.collect(this.writes.peekLast());
        while (!this.deferred.isEmpty()) {
            Iterator<Storage> it = this.deferred.iterator();
            Storage next = it.next();
            it.remove();
            this.visit(next, true);
        }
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
