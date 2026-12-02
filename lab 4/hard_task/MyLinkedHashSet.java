import java.util.Objects;

public class MyLinkedHashSet<E> {
    private static class Entry<E> {
        final E key;
        final int hash;
        Entry<E> bucketNext;
        Entry<E> before;
        Entry<E> after;

        Entry(E key, int hash, Entry<E> bucketNext) {
            this.key = key;
            this.hash = hash;
            this.bucketNext = bucketNext;
        }
    }

    private Entry<E>[] table;
    private Entry<E> head;
    private Entry<E> tail;
    private int size;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        this.table = (Entry<E>[]) new Entry[16];
    }

    public boolean add(E e) {
        int h = hash(e);
        int idx = indexFor(h, table.length);

        for (Entry<E> curr = table[idx]; curr != null; curr = curr.bucketNext) {
            if (curr.hash == h && Objects.equals(e, curr.key)) {
                return false;
            }
        }

        if (size + 1 > table.length * 0.75) {
            resize();
            idx = indexFor(h, table.length);
        }

        Entry<E> entry = new Entry<>(e, h, table[idx]);
        table[idx] = entry;
        linkOrderLast(entry);
        size++;
        return true;
    }

    @SuppressWarnings("unchecked")
    public boolean addAll(MyList<? extends E> c) {
        if (c == null) {
            throw new NullPointerException();
        }
        boolean modified = false;
        Object[] arr = c.toArray();
        for (Object item : arr) {
            if (add((E) item)) {
                modified = true;
            }
        }
        return modified;
    }

    public boolean contains(Object o) {
        int h = hash(o);
        int idx = indexFor(h, table.length);
        for (Entry<E> curr = table[idx]; curr != null; curr = curr.bucketNext) {
            if (curr.hash == h && Objects.equals(o, curr.key)) {
                return true;
            }
        }
        return false;
    }

    public boolean remove(Object o) {
        int h = hash(o);
        int idx = indexFor(h, table.length);
        Entry<E> prev = null;
        Entry<E> curr = table[idx];

        while (curr != null) {
            if (curr.hash == h && Objects.equals(o, curr.key)) {
                if (prev == null) {
                    table[idx] = curr.bucketNext;
                } else {
                    prev.bucketNext = curr.bucketNext;
                }
                unlinkOrder(curr);
                size--;
                return true;
            }
            prev = curr;
            curr = curr.bucketNext;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        head = null;
        tail = null;
        size = 0;
    }

    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Entry<E> curr = head; curr != null; curr = curr.after) {
            result[i++] = curr.key;
        }
        return result;
    }

    private void linkOrderLast(Entry<E> entry) {
        if (tail == null) {
            head = entry;
            tail = entry;
        } else {
            tail.after = entry;
            entry.before = tail;
            tail = entry;
        }
    }

    private void unlinkOrder(Entry<E> entry) {
        if (entry.before == null) {
            head = entry.after;
        } else {
            entry.before.after = entry.after;
        }

        if (entry.after == null) {
            tail = entry.before;
        } else {
            entry.after.before = entry.before;
        }

        entry.before = null;
        entry.after = null;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<E>[] newTable = (Entry<E>[]) new Entry[table.length * 2];
        for (Entry<E> curr = head; curr != null; curr = curr.after) {
            int idx = indexFor(curr.hash, newTable.length);
            curr.bucketNext = newTable[idx];
            newTable[idx] = curr;
        }
        table = newTable;
    }

    private int hash(Object key) {
        if (key == null) {
            return 0;
        }
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int indexFor(int hash, int length) {
        return hash & (length - 1);
    }
}