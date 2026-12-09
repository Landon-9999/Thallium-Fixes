package me.landon9999.thalliumfixes.mixin.compat.projectex;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.util.Arrays;
import java.util.Locale;

public final class InventoryScanBenchmark {
    private static final int PASSES = 64;
    private final Object ingredient = new Object();
    private final Object[] items = new Object[36];
    private final NBTTagCompound[] tags = new NBTTagCompound[items.length];
    private final NBTTagCompound required = new NBTTagCompound();

    private InventoryScanBenchmark(boolean sameItem) {
        Arrays.fill(items, new Object());
        if (sameItem) items[0] = ingredient;
        NBTTagList contents = new NBTTagList();
        for (int i = 0; i < 54; i++) {
            NBTTagCompound entry = new NBTTagCompound();
            entry.setInteger("slot", i);
            entry.setIntArray("data", new int[32]);
            contents.appendTag(entry);
        }
        tags[0] = new NBTTagCompound();
        tags[0].setTag("items", contents);
        int last = items.length - 1;
        items[last] = ingredient;
        required.setString("variant", "wanted");
        tags[last] = required.copy();
    }

    private static final String[] MODES = {"baseline", "item filter", "item filter + pass guards"};

    private static final class Run {
        int scans;
        int copies;
        int fromInventory;
        int fromTablet;
    }

    private Run scan(int mode, int inventory, int emc, int capacity, int passes) {
        Run run = new Run();
        int count = 0;
        int lastSlot = items.length - 1;
        for (int pass = 0; pass < passes; pass++) {
            int before = count;
            if (mode < 2 || count < capacity) {
                run.scans++;
                for (int slot = 0; slot < items.length; slot++) {
                    if ((slot == lastSlot && inventory == 0) || (mode > 0 && items[slot] != ingredient)) continue;
                    NBTTagCompound tag = tags[slot];
                    if (tag != null) {
                        tag = tag.copy();
                        run.copies++;
                    }
                    if (items[slot] == ingredient && required.equals(tag) && count < capacity) {
                        if (slot != lastSlot) throw new AssertionError("Wrong ingredient slot: " + slot);
                        inventory--;
                        run.fromInventory++;
                        count++;
                        break;
                    }
                }
            }
            if (emc > 0 && count < capacity) {
                emc--;
                run.fromTablet++;
                count++;
            }
            if (mode == 2 && before == count) break;
        }
        return run;
    }

    private void measure(String name, int inventory, int emc, int capacity, int passes,
                         int expectedInventory, int expectedTablet, int expectedScans) {
        long[][] times = new long[MODES.length][15];
        Run[] runs = new Run[MODES.length];
        for (int round = -30; round < times[0].length; round++) {
            for (int step = 0; step < MODES.length; step++) {
                int mode = Math.floorMod(round + step, MODES.length);
                long start = System.nanoTime();
                Run run = scan(mode, inventory, emc, capacity, passes);
                long elapsed = System.nanoTime() - start;
                int decoyCopies = mode == 0 || items[0] == ingredient ? run.scans : 0;
                int ingredientCopies = inventory > expectedInventory ? run.scans : expectedInventory;
                if (run.fromInventory != expectedInventory || run.fromTablet != expectedTablet
                        || run.scans != (mode == 2 ? expectedScans : passes)
                        || run.copies != decoyCopies + ingredientCopies) throw new AssertionError(name + ": " + MODES[mode]);
                if (round >= 0) times[mode][round] = elapsed;
                runs[mode] = run;
            }
        }
        for (int mode = 0; mode < MODES.length; mode++) {
            Arrays.sort(times[mode]);
            System.out.printf(Locale.ROOT, "%s, %s: %.3f ms, %d inventory scans, %d NBT copies%n", name, MODES[mode],
                    times[mode][times[mode].length / 2] / 1e6, runs[mode].scans, runs[mode].copies);
        }
    }

    public static void main(String[] args) {
        new InventoryScanBenchmark(false).measure("different-item", 64, 0, 64, PASSES, 64, 0, 64);
        InventoryScanBenchmark sameItem = new InventoryScanBenchmark(true);
        sameItem.measure("same-item", 64, 0, 64, PASSES, 64, 0, 64);
        sameItem.measure("missing", 0, 0, 64, PASSES, 0, 0, 1);
        sameItem.measure("partial + EMC", 1, 2, 64, PASSES, 1, 2, 3);
        sameItem.measure("unstackable", 2, 2, 1, PASSES, 1, 0, 1);
        sameItem.measure("EMC only", 0, 64, 64, PASSES, 0, 64, 64);
        sameItem.measure("single pass", 64, 64, 64, 1, 1, 1, 1);
    }
}
