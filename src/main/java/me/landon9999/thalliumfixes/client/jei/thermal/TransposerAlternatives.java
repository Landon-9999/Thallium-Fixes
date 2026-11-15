package me.landon9999.thalliumfixes.client.jei.thermal;

import java.util.AbstractList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.function.Supplier;

public final class TransposerAlternatives<T> extends AbstractList<T> {
    private final int size;
    private final Supplier<List<T>> factory;

    public TransposerAlternatives(int size, Supplier<List<T>> factory) {
        this.size = size;
        this.factory = factory;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public T get(int index) {
        checkPosition(index, false);
        return factory.get().get(index);
    }

    @Override
    public Iterator<T> iterator() {
        return listIterator(0);
    }

    @Override
    public ListIterator<T> listIterator(int index) {
        checkPosition(index, true);
        if (size == 0) return Collections.<T>emptyList().listIterator();
        return Collections.unmodifiableList(factory.get()).listIterator(index);
    }

    @Override
    public Object[] toArray() {
        return size == 0 ? new Object[0] : factory.get().toArray();
    }

    @Override
    public <V> V[] toArray(V[] destination) {
        return size == 0 ? Collections.<T>emptyList().toArray(destination) : factory.get().toArray(destination);
    }

    private void checkPosition(int index, boolean endAllowed) {
        if (index < 0 || index > size || (!endAllowed && index == size)) {
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        }
    }
}
