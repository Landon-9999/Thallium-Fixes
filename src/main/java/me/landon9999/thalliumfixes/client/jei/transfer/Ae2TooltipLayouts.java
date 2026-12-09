package me.landon9999.thalliumfixes.client.jei.transfer;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class Ae2TooltipLayouts {
    private static final Set<Object> REGISTERED = Collections.newSetFromMap(new WeakHashMap<>());

    private Ae2TooltipLayouts() { }

    public static boolean register(Object layout) {
        return REGISTERED.add(layout);
    }
}
