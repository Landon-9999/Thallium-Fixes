package me.landon9999.thalliumfixes.server.save;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.storage.IThreadedFileIO;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

public final class ChunkSaveQueueCheck {
    private final ChunkPos first = new ChunkPos(3, -2);
    private final ChunkPos second = new ChunkPos(0, 0);
    private final Map<ChunkPos, NBTTagCompound> pending = new HashMap<>();
    private final Map<ChunkPos, Integer> disk = new HashMap<>();
    private final ArrayDeque<IThreadedFileIO> scheduled = new ArrayDeque<>();
    private final ChunkSaveQueue queue = new ChunkSaveQueue(pending, this::write, scheduled::add, 1);
    private boolean failing;
    private int writes;
    private NBTTagCompound replacement;

    public static void main(String[] args) {
        new ChunkSaveQueueCheck().snapshots();
        new ChunkSaveQueueCheck().recovery();
        new ChunkSaveQueueCheck().supersession();
    }

    private void write(ChunkPos pos, NBTTagCompound tag) throws IOException {
        writes++;
        if (replacement != null) {
            queue.add(pos, replacement);
            replacement = null;
        }
        if (failing && first.equals(pos)) throw new IOException("simulated disk failure");
        disk.put(pos, tag.getCompoundTag("inventory").getInteger("items"));
    }

    private static NBTTagCompound chest(int count) {
        NBTTagCompound inventory = new NBTTagCompound();
        inventory.setInteger("items", count);
        NBTTagCompound data = new NBTTagCompound();
        data.setTag("inventory", inventory);
        return data;
    }

    private void snapshots() {
        NBTTagCompound a = chest(64);
        NBTTagCompound b = chest(0);
        queue.add(first, a);
        queue.add(second, b);
        IThreadedFileIO job = scheduled.remove();
        if (!job.writeNextIO() || disk.size() != 1) throw new AssertionError("IO budget exceeded");
        a.getCompoundTag("inventory").setInteger("items", 0);
        b.getCompoundTag("inventory").setInteger("items", 64);
        queue.flush();
        if (job.writeNextIO() || !scheduled.isEmpty() || !pending.isEmpty()) throw new AssertionError("late write after barrier");
        if (disk.get(first) != 64 || disk.get(second) != 0) throw new AssertionError("mixed inventory snapshots");
        queue.add(first, a);
        queue.add(first, chest(9));
        IThreadedFileIO next = scheduled.remove();
        if (next == job || next.writeNextIO() || disk.get(first) != 9 || writes != 3) throw new AssertionError("stale write");
    }

    private void recovery() {
        failing = true;
        queue.add(first, chest(20));
        queue.add(second, chest(3));
        IThreadedFileIO job = scheduled.remove();
        if (!job.writeNextIO() || job.writeNextIO() || queue.failureCount() != 1 || disk.get(second) != 3)
            throw new AssertionError("failure prevented other chunks from saving");
        queue.flush();
        if (queue.failureCount() != 1 || pending.get(first).getCompoundTag("inventory").getInteger("items") != 20)
            throw new AssertionError("failed snapshot lost during flush");
        failing = false;
        queue.retryFailed();
        if (scheduled.remove().writeNextIO() || queue.failureCount() != 0 || disk.get(first) != 20 || !pending.isEmpty())
            throw new AssertionError("failed chunk did not recover");
    }

    private void supersession() {
        replacement = chest(22);
        queue.add(first, chest(11));
        IThreadedFileIO job = scheduled.remove();
        if (!job.writeNextIO() || job.writeNextIO() || disk.get(first) != 22 || !pending.isEmpty())
            throw new AssertionError("new snapshot disappeared during write");
        failing = true;
        queue.add(first, chest(33));
        if (scheduled.remove().writeNextIO()) throw new AssertionError("unbounded retries");
        failing = false;
        queue.add(first, chest(44));
        queue.flush();
        if (scheduled.remove().writeNextIO() || disk.get(first) != 44 || !pending.isEmpty() || queue.failureCount() != 0)
            throw new AssertionError("failed snapshot overwrote replacement");
    }
}
