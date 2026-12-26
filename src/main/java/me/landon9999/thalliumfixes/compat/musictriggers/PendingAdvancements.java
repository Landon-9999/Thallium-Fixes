package me.landon9999.thalliumfixes.compat.musictriggers;

import mods.thecomputerizer.theimpossiblelibrary.api.resource.ResourceLocationAPI;

import java.util.ArrayList;
import java.util.function.Predicate;

public final class PendingAdvancements<T> {
    public static final PendingAdvancements<ResourceLocationAPI<?>> CLIENT = new PendingAdvancements<>();

    private final ArrayList<T> events = new ArrayList<>();
    private int available = -1;
    private boolean latestPending;

    public synchronized void add(T id) {
        events.add(id);
        latestPending = true;
    }

    public synchronized void beginSelection() {
        if (available < 0) available = events.size();
    }

    public synchronized boolean consume(Predicate<T> matches) {
        for (int i = 0; i < available; i++) {
            if (matches.test(events.get(i))) {
                if (i == events.size() - 1) latestPending = false;
                events.remove(i);
                available--;
                return true;
            }
        }
        return false;
    }

    public synchronized void finishSelection() {
        if (available > 0) {
            int expired = available == events.size() && latestPending ? available - 1 : available;
            if (expired > 0) events.subList(0, expired).clear();
        }
        available = -1;
    }

    public synchronized void clear() {
        events.clear();
        latestPending = false;
        available = -1;
    }
}
