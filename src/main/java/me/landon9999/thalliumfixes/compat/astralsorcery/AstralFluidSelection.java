package me.landon9999.thalliumfixes.compat.astralsorcery;

import net.minecraft.util.WeightedRandom;

import java.util.List;
import java.util.Random;

public final class AstralFluidSelection {
    private AstralFluidSelection() {
    }

    public static int[] parseDimensions(String field) {
        String[] parts = field.split(",", -1);
        int[] dimensions = new int[parts.length];
        for (int i = 0; i < parts.length; i++) dimensions[i] = Integer.parseInt(parts[i].trim());
        return dimensions;
    }

    public static boolean needsDimensionSelection(List<? extends WeightedRandom.Item> entries) {
        long total = 0;
        boolean restricted = false;
        for (WeightedRandom.Item entry : entries) {
            if (entry.itemWeight < 0) throw new IllegalArgumentException("Astral fluid rarity must not be negative.");
            total += entry.itemWeight;
            restricted |= ((FluidRarityEntryAccess) entry).thalliumfixes$getAllowedDimensions() != null;
        }
        return restricted || total == 0 || total > Integer.MAX_VALUE;
    }

    public static <T extends WeightedRandom.Item> T select(Random random, List<T> entries, int dimension) {
        long total = 0;
        for (T entry : entries) {
            if (entry.itemWeight < 0) throw new IllegalArgumentException("Astral fluid rarity must not be negative.");
            if (allows(entry, dimension)) total += entry.itemWeight;
        }
        if (total == 0) return null;
        long choice;
        if (total <= Integer.MAX_VALUE) {
            choice = random.nextInt((int) total);
        } else {
            long bits;
            do {
                bits = random.nextLong() >>> 1;
                choice = bits % total;
            } while (bits - choice + total - 1 < 0);
        }
        for (T entry : entries) {
            if (!allows(entry, dimension)) continue;
            choice -= entry.itemWeight;
            if (choice < 0) return entry;
        }
        throw new IllegalStateException("Astral fluid rarity table changed during selection.");
    }

    private static boolean allows(WeightedRandom.Item entry, int dimension) {
        int[] allowed = ((FluidRarityEntryAccess) entry).thalliumfixes$getAllowedDimensions();
        if (allowed == null) return true;
        for (int candidate : allowed) if (candidate == dimension) return true;
        return false;
    }
}
