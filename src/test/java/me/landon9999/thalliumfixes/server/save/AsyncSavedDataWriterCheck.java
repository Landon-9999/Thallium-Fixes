package me.landon9999.thalliumfixes.server.save;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class AsyncSavedDataWriterCheck {
    private static final class Entry extends WorldSavedData {
        final NBTTagCompound value = new NBTTagCompound();
        int snapshots;

        Entry(String name, int initial) {
            super(name);
            change(initial);
        }

        void change(int next) {
            value.setInteger("value", next);
            markDirty();
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound target) {
            snapshots++;
            return value;
        }

        @Override
        public void readFromNBT(NBTTagCompound source) {
            value.setInteger("value", source.getInteger("value"));
        }
    }

    private static final class Entries {
        final Path dir;
        final List<WorldSavedData> list = new ArrayList<>();
        final MapStorage owner = new MapStorage(null);
        final AsyncSavedDataWriter.Storage storage;

        Entries(Path dir, int count) {
            this.dir = dir;
            storage = new AsyncSavedDataWriter.Storage(owner, list, name -> dir.resolve(name + ".dat").toFile());
            for (int i = 0; i < count; i++) list.add(new Entry("entry" + i, i));
        }

        Entry at(int i) {
            return (Entry) list.get(i);
        }

        void expectDisk(int i, int value) throws IOException {
            try (InputStream in = Files.newInputStream(dir.resolve("entry" + i + ".dat"))) {
                NBTTagCompound root = CompressedStreamTools.readCompressed(in);
                NBTTagCompound data = root.getCompoundTag("data");
                require(data.hasKey("value", 3) && data.getInteger("value") == value, "wrong saved value: entry" + i);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("saved-data-check");
        try {
            incremental(Files.createDirectory(root.resolve("incremental")));
            forced(Files.createDirectory(root.resolve("forced")));
            failure(root.resolve("initially-missing"));
        } finally {
            remove(root);
        }
    }

    private static void incremental(Path dir) throws IOException {
        Entries entries = new Entries(dir, 18);
        try (AsyncSavedDataWriter writer = new AsyncSavedDataWriter()) {
            writer.save(entries.storage);
            writer.save(entries.storage);
            require(entries.at(16).isDirty() && entries.at(16).snapshots == 0, "saturation cleared or serialized data");
            entries.at(0).change(100);
            entries.at(16).change(116);
            Entry removed = entries.at(17);
            entries.list.remove(17);
            entries.list.add(new Entry(removed.mapName, 117));
            writer.beforeLoad(entries.storage, "entry15");
            entries.expectDisk(0, 0);
            require(!Files.exists(dir.resolve("entry16.dat")), "deferred data written early");
            writer.tick();
            require(!entries.at(16).isDirty() && !entries.at(17).isDirty(), "next tick did not resume");
            require(removed.snapshots == 0, "an obsolete entry was serialized");
            writer.flush();
            entries.expectDisk(0, 100);
            entries.expectDisk(16, 116);
            entries.expectDisk(17, 117);
            entries.at(17).change(217);
            writer.tick();
            require(entries.at(17).isDirty(), "duplicate retry outlived the completed pass");
        }
    }

    private static void forced(Path dir) throws IOException {
        Entries entries = new Entries(dir, 18);
        try (AsyncSavedDataWriter writer = new AsyncSavedDataWriter()) {
            writer.save(entries.storage);
            entries.at(0).change(200);
            entries.at(17).change(217);
            writer.flush();
            entries.expectDisk(0, 200);
            entries.expectDisk(17, 217);
            for (int i = 0; i < 18; i++) entries.at(i).change(300 + i);
            writer.save(entries.storage);
            entries.at(17).change(417);
            writer.unload(entries.owner);
            entries.expectDisk(17, 417);
            entries.at(17).change(517);
            writer.tick();
            require(entries.at(17).isDirty(), "unloaded storage was revisited");
            for (int i = 0; i < 18; i++) entries.at(i).change(600 + i);
            writer.save(entries.storage);
            entries.at(0).change(700);
            entries.at(17).change(717);
        }
        entries.expectDisk(0, 700);
        entries.expectDisk(17, 717);
    }

    private static void failure(Path dir) throws IOException {
        Entries entries = new Entries(dir, 1);
        try (AsyncSavedDataWriter writer = new AsyncSavedDataWriter()) {
            writer.save(entries.storage);
            writer.beforeLoad(entries.storage, "entry0");
            require(entries.at(0).isDirty(), "failed write not restored");
            Files.createDirectory(dir);
            entries.at(0).change(42);
            writer.tick();
            require(!entries.at(0).isDirty(), "failed write not retried");
            writer.flush();
            entries.expectDisk(0, 42);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void remove(Path path) throws IOException {
        if (Files.isDirectory(path)) {
            try (DirectoryStream<Path> children = Files.newDirectoryStream(path)) {
                for (Path child : children) remove(child);
            }
        }
        Files.delete(path);
    }
}
