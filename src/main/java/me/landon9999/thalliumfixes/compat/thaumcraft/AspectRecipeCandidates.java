package me.landon9999.thalliumfixes.compat.thaumcraft;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;

import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Function;

public final class AspectRecipeCandidates<K, I> {
    private final K[] keys;
    private final int[] next;
    private final Reference2IntOpenHashMap<I> first = new Reference2IntOpenHashMap<>();
    private final int firstUnindexed;

    public AspectRecipeCandidates(K[] orderedKeys, Function<K, I> fixedOutput) {
        keys = orderedKeys;
        next = new int[keys.length];
        first.defaultReturnValue(-1);
        for (int i = keys.length - 1; i >= 0; --i) {
            next[i] = first.put(fixedOutput.apply(keys[i]), i);
        }
        firstUnindexed = first.removeInt(null);
    }

    public int size() {
        return keys.length;
    }

    public Iterator<K> forOutput(I item) {
        int head = first.getInt(item);
        if (head < 0 && firstUnindexed < 0) return Collections.emptyIterator();
        return new Iterator<K>() {
            private int match = head;
            private int unindexed = firstUnindexed;

            @Override
            public boolean hasNext() {
                return match >= 0 || unindexed >= 0;
            }

            @Override
            public K next() {
                if (match >= 0 && (unindexed < 0 || match < unindexed)) {
                    int i = match;
                    match = next[i];
                    return keys[i];
                }
                if (unindexed < 0) throw new NoSuchElementException();
                int i = unindexed;
                unindexed = next[i];
                return keys[i];
            }
        };
    }
}
