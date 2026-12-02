package me.landon9999.thalliumfixes.client.jei.transfer;

import java.util.Arrays;

final class AssignmentSearch {
    private final int[][] pools;
    private final int[][] counts;
    private final long[] available;
    private final int[] current;
    private final int[] best;
    private int bestSize;

    private final int[] minimumCost;
    private final int[] used;
    private final int[] firstOwner;
    private final int[] nextOwner;
    private final int[] visited;

    static int[] solve(int[][] pools, int[][] counts, long[] available) {
        int[] best = new int[pools.length];
        int bestSize = 0;
        int nonempty = 0;
        for (int row = 0; row < pools.length; row++) {
            best[row] = -1;
            if (pools[row].length != 0) {
                nonempty++;
            }
            for (int choice = 0; choice < pools[row].length; choice++) {
                int pool = pools[row][choice];
                int count = counts[row][choice];
                if (available[pool] >= count) {
                    available[pool] -= count;
                    best[row] = choice;
                    bestSize++;
                    break;
                }
            }
        }
        for (int row = 0; row < pools.length; row++) {
            int choice = best[row];
            if (choice >= 0) {
                available[pools[row][choice]] += counts[row][choice];
            }
        }
        if (bestSize < nonempty) {
            new AssignmentSearch(pools, counts, available, best, bestSize).search(0, 0);
        }
        return best;
    }

    private AssignmentSearch(int[][] pools, int[][] counts, long[] available, int[] best, int bestSize) {
        this.pools = pools;
        this.counts = counts;
        this.available = available;
        this.current = new int[pools.length];
        this.best = best;
        this.bestSize = bestSize;
        this.minimumCost = new int[available.length];
        this.used = new int[available.length];
        this.firstOwner = new int[available.length];
        this.nextOwner = new int[pools.length];
        this.visited = new int[available.length];
        Arrays.fill(minimumCost, Integer.MAX_VALUE);
        for (int row = 0; row < pools.length; row++) {
            for (int choice = 0; choice < pools[row].length; choice++) {
                int pool = pools[row][choice];
                minimumCost[pool] = Math.min(minimumCost[pool], counts[row][choice]);
            }
        }
    }

    private void search(int row, int assigned) {
        if (assigned + (pools.length - row) <= bestSize) {
            return;
        }
        int limit = assigned + relaxedMaximum(row);
        if (limit <= bestSize) {
            return;
        }
        if (limit == assigned) {
            bestSize = assigned;
            System.arraycopy(current, 0, best, 0, row);
            Arrays.fill(best, row, best.length, -1);
            return;
        }
        for (int choice = 0; choice < pools[row].length; choice++) {
            int pool = pools[row][choice];
            int count = counts[row][choice];
            if (available[pool] >= count) {
                current[row] = choice;
                available[pool] -= count;
                search(row + 1, assigned + 1);
                available[pool] += count;
                if (bestSize == limit) {
                    return;
                }
            }
        }
        current[row] = -1;
        search(row + 1, assigned);
    }

    private int relaxedMaximum(int start) {
        Arrays.fill(used, 0);
        Arrays.fill(firstOwner, -1);
        Arrays.fill(visited, 0);
        int matched = 0;
        for (int row = start; row < pools.length; row++) {
            if (augment(row, row + 1)) {
                matched++;
            }
        }
        return matched;
    }

    private boolean augment(int row, int visit) {
        for (int choice = 0; choice < pools[row].length; choice++) {
            int pool = pools[row][choice];
            if (visited[pool] == visit || available[pool] < counts[row][choice]) {
                continue;
            }
            visited[pool] = visit;
            if ((used[pool] + 1L) * minimumCost[pool] <= available[pool]) {
                used[pool]++;
                nextOwner[row] = firstOwner[pool];
                firstOwner[pool] = row;
                return true;
            }
            int previous = -1;
            for (int owner = firstOwner[pool]; owner != -1; owner = nextOwner[owner]) {
                int next = nextOwner[owner];
                if (augment(owner, visit)) {
                    nextOwner[row] = next;
                    if (previous == -1) {
                        firstOwner[pool] = row;
                    } else {
                        nextOwner[previous] = row;
                    }
                    return true;
                }
                previous = owner;
            }
        }
        return false;
    }
}
