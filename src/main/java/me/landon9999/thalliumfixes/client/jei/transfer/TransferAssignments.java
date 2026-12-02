package me.landon9999.thalliumfixes.client.jei.transfer;

import me.landon9999.thalliumfixes.mixin.client.jei.transfer.CandidateGroupAccessor;
import me.landon9999.thalliumfixes.mixin.client.jei.transfer.RequiredIngredientAccessor;
import mezz.jei.startup.StackHelper;
import net.minecraft.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class TransferAssignments {
    private static final int[] EMPTY = {};

    private TransferAssignments() {}

    public static boolean fill(List<RequiredIngredientAccessor> ingredients, Map<Integer, ItemStack> stacks,
                               StackHelper.MatchingItemsResult result) {
        Map<Integer, Integer> poolByFirstSlot = new HashMap<>();
        long[] available = new long[stacks.size()];
        Integer[] firstSlot = new Integer[stacks.size()];
        int[][] pools = new int[ingredients.size()][];
        int[][] counts = new int[ingredients.size()][];
        for (int row = 0; row < pools.length; row++) {
            List<CandidateGroupAccessor> groups = ingredients.get(row).thalliumfixes$getCandidateGroups();
            int nonempty = 0;
            for (int g = 0; g < groups.size(); g++) {
                if (!groups.get(g).thalliumfixes$getSlotIndexes().isEmpty()) {
                    nonempty++;
                }
            }
            if (nonempty == 0) {
                pools[row] = counts[row] = EMPTY;
                continue;
            }
            pools[row] = new int[nonempty];
            counts[row] = new int[nonempty];
            int choice = 0;
            for (int g = 0; g < groups.size(); g++) {
                CandidateGroupAccessor group = groups.get(g);
                List<Integer> slots = group.thalliumfixes$getSlotIndexes();
                if (slots.isEmpty()) {
                    continue;
                }
                Integer first = slots.get(0);
                Integer pool = poolByFirstSlot.get(first);
                if (pool == null) {
                    pool = poolByFirstSlot.size();
                    poolByFirstSlot.put(first, pool);
                    firstSlot[pool] = first;
                    long total = 0;
                    for (int s = 0; s < slots.size(); s++) {
                        total += stacks.get(slots.get(s)).getCount();
                    }
                    if (total > Integer.MAX_VALUE) {
                        return false;
                    }
                    available[pool] = total;
                }
                pools[row][choice] = pool;
                counts[row][choice] = group.thalliumfixes$getRequiredCount();
                choice++;
            }
        }
        int[] best = AssignmentSearch.solve(pools, counts, available);
        for (int row = 0; row < best.length; row++) {
            RequiredIngredientAccessor ingredient = ingredients.get(row);
            int choice = best[row];
            if (choice < 0) {
                result.missingItems.add(ingredient.thalliumfixes$getIngredientIndex());
            } else {
                int recipeSlot = ingredient.thalliumfixes$getRecipeSlotNumber();
                result.matchingItems.put(recipeSlot, firstSlot[pools[row][choice]]);
                result.matchingItemCounts.put(recipeSlot, counts[row][choice]);
            }
        }
        return true;
    }
}
