package me.landon9999.thalliumfixes.client.jei.transfer;

import com.google.common.collect.Iterators;
import mezz.jei.startup.StackHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;

public final class IndexedCandidateGroups extends ArrayList<Object> {
    private final StackHelper stackHelper;
    private final Map<Item, Map<String, Object>> groupsByItem = new IdentityHashMap<>();
    private Map<String, Object> pendingGroups;
    private String pendingUid;

    public IndexedCandidateGroups(StackHelper stackHelper) {
        this.stackHelper = stackHelper;
    }

    public Iterator<Object> matching(ItemStack requiredStack) {
        Item item = requiredStack.getItem();
        pendingGroups = groupsByItem.get(item);
        if (pendingGroups == null) {
            pendingGroups = new HashMap<>();
            groupsByItem.put(item, pendingGroups);
        }
        pendingUid = stackHelper.getUniqueIdentifierForStack(requiredStack, StackHelper.UidMode.NORMAL);
        Object group = pendingGroups.get(pendingUid);
        return group == null ? Collections.emptyList().iterator() : Iterators.singletonIterator(group);
    }

    @Override
    public boolean add(Object group) {
        pendingGroups.put(pendingUid, group);
        return super.add(group);
    }
}
