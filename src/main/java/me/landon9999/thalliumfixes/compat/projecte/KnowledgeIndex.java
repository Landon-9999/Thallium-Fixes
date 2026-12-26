package me.landon9999.thalliumfixes.compat.projecte;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class KnowledgeIndex<K, V> {
    private final Map<K, List<V>> byItem = new HashMap<>();
    private final Function<V, K> item;
    private int indexed;

    public KnowledgeIndex(Function<V, K> item) {
        this.item = item;
    }

    public List<V> candidates(List<V> knowledge, V candidate) {
        while (indexed < knowledge.size()) {
            V entry = knowledge.get(indexed);
            byItem.computeIfAbsent(item.apply(entry), ignored -> new ArrayList<>(1)).add(entry);
            indexed++;
        }
        return byItem.getOrDefault(item.apply(candidate), Collections.emptyList());
    }
}
