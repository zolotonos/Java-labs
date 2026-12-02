import java.util.Objects;

public class MyCache<K, V> {
    private static class CacheEntry<K, V> {
        final K key;
        V value;
        final int hash;
        long expireAt;
        CacheEntry<K, V> bucketNext;
        CacheEntry<K, V> prev;
        CacheEntry<K, V> next;

        CacheEntry(K key, V value, int hash, long expireAt, CacheEntry<K, V> bucketNext) {
            this.key = key;
            this.value = value;
            this.hash = hash;
            this.expireAt = expireAt;
            this.bucketNext = bucketNext;
        }
    }

    private final int maxCapacity;
    private final long ttlMillis;
    private final CacheEntry<K, V>[] table;
    private CacheEntry<K, V> head;
    private CacheEntry<K, V> tail;
    private int size;

    @SuppressWarnings("unchecked")
    public MyCache(int maxCapacity, long ttlMillis) {
        if (maxCapacity <= 0 || ttlMillis < 0) {
            throw new IllegalArgumentException();
        }
        this.maxCapacity = maxCapacity;
        this.ttlMillis = ttlMillis;
        int cap = 16;
        while (cap < maxCapacity * 2) {
            cap <<= 1;
        }
        this.table = (CacheEntry<K, V>[]) new CacheEntry[cap];
    }

    public void put(K key, V value) {
        if (key == null || value == null) {
            throw new NullPointerException();
        }

        long now = System.currentTimeMillis();
        purgeExpired(now);

        int h = hash(key);
        int idx = indexFor(h, table.length);

        for (CacheEntry<K, V> curr = table[idx]; curr != null; curr = curr.bucketNext) {
            if (curr.hash == h && Objects.equals(key, curr.key)) {
                curr.value = value;
                curr.expireAt = now + ttlMillis;
                moveToHead(curr);
                return;
            }
        }

        if (size >= maxCapacity && tail != null) {
            removeEntry(tail);
        }

        CacheEntry<K, V> entry = new CacheEntry<>(key, value, h, now + ttlMillis, table[idx]);
        table[idx] = entry;
        addToHead(entry);
        size++;
    }

    public void putAll(MyCache<? extends K, ? extends V> other) {
        if (other == null) {
            throw new NullPointerException();
        }
        long now = System.currentTimeMillis();
        CacheEntry<? extends K, ? extends V> curr = other.tail;
        while (curr != null) {
            if (!other.isExpired(curr, now)) {
                put(curr.key, curr.value);
            }
            curr = curr.prev;
        }
    }

    public V get(Object key) {
        if (key == null) {
            throw new NullPointerException();
        }

        CacheEntry<K, V> entry = findEntry(key);
        if (entry == null) {
            return null;
        }

        long now = System.currentTimeMillis();
        if (isExpired(entry, now)) {
            removeEntry(entry);
            return null;
        }

        moveToHead(entry);
        return entry.value;
    }

    public V remove(Object key) {
        if (key == null) {
            throw new NullPointerException();
        }

        CacheEntry<K, V> entry = findEntry(key);
        if (entry == null) {
            return null;
        }

        long now = System.currentTimeMillis();
        V val = isExpired(entry, now) ? null : entry.value;
        removeEntry(entry);
        return val;
    }

    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    public int size() {
        purgeExpired(System.currentTimeMillis());
        return size;
    }

    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        head = null;
        tail = null;
        size = 0;
    }

    private CacheEntry<K, V> findEntry(Object key) {
        int h = hash(key);
        int idx = indexFor(h, table.length);
        for (CacheEntry<K, V> curr = table[idx]; curr != null; curr = curr.bucketNext) {
            if (curr.hash == h && Objects.equals(key, curr.key)) {
                return curr;
            }
        }
        return null;
    }

    private void removeEntry(CacheEntry<K, V> target) {
        int idx = indexFor(target.hash, table.length);
        CacheEntry<K, V> prev = null;
        CacheEntry<K, V> curr = table[idx];

        while (curr != null) {
            if (curr == target) {
                if (prev == null) {
                    table[idx] = curr.bucketNext;
                } else {
                    prev.bucketNext = curr.bucketNext;
                }
                break;
            }
            prev = curr;
            curr = curr.bucketNext;
        }

        unlink(target);
        size--;
    }

    private void purgeExpired(long now) {
        CacheEntry<K, V> curr = tail;
        while (curr != null) {
            CacheEntry<K, V> prev = curr.prev;
            if (isExpired(curr, now)) {
                removeEntry(curr);
            }
            curr = prev;
        }
    }

    private boolean isExpired(CacheEntry<K, V> entry, long now) {
        return ttlMillis > 0 && now >= entry.expireAt;
    }

    private void addToHead(CacheEntry<K, V> entry) {
        entry.prev = null;
        entry.next = head;
        if (head != null) {
            head.prev = entry;
        }
        head = entry;
        if (tail == null) {
            tail = entry;
        }
    }

    private void moveToHead(CacheEntry<K, V> entry) {
        if (entry == head) {
            return;
        }
        unlink(entry);
        addToHead(entry);
    }

    private void unlink(CacheEntry<K, V> entry) {
        if (entry.prev != null) {
            entry.prev.next = entry.next;
        } else {
            head = entry.next;
        }

        if (entry.next != null) {
            entry.next.prev = entry.prev;
        } else {
            tail = entry.prev;
        }

        entry.prev = null;
        entry.next = null;
    }

    private int hash(Object key) {
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int indexFor(int hash, int length) {
        return hash & (length - 1);
    }
}