package hw5;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class OpenAddressingHashMap<K, V> implements Map<K, V> {
  private static final int[] PRIMES = {
      2, 5, 11, 23, 47, 97, 197, 397, 797, 1597, 3203, 6421, 12853,
      25717, 51437, 102877, 205759, 411527, 823117, 1646237,
      3292489, 6584983, 13169977
  };

  private Entry<K, V>[] table;
  private int size;
  private int capacity;

  /**
   * Initializes an OpenAddressingHashMap with default capacity and size.
   */
  @SuppressWarnings("unchecked")
  public OpenAddressingHashMap() {
    this.capacity = PRIMES[0];
    this.table = (Entry<K, V>[]) new Entry[capacity];
    this.size = 0;
  }

  private static class Entry<K, V> {
    final K key;
    V value;
    boolean isDeleted;

    Entry(K key, V value) {
      this.key = key;
      this.value = value;
      this.isDeleted = false;
    }
  }

  @Override
  public void insert(K k, V v) throws IllegalArgumentException {
    if (k == null || has(k)) {
      throw new IllegalArgumentException();
    }
    growIfNeeded();
    int index = hash(k);
    while (table[index] != null && !table[index].isDeleted) {
      index = (index + 1) % capacity;
    }
    table[index] = new Entry<>(k, v);
    size++;
  }

  private int hash(K key) {
    return Math.abs(key.hashCode()) % capacity;
  }

  private void growIfNeeded() {
    if ((double) size / capacity > 0.75) {
      int newCapacity = capacity;
      for (int i : PRIMES) {
        if (i > capacity) {
          newCapacity = i;
          break;
        }
      }
      if (newCapacity == capacity) {
        newCapacity *= 2;
      }
      reHash(newCapacity);
    }
  }

  @SuppressWarnings("unchecked")
  private void reHash(int newCapacity) {
    size = 0;
    Entry<K, V>[] oldTable = table;
    table = (Entry<K, V>[]) new Entry[newCapacity];
    capacity = newCapacity;
    for (Entry<K, V> entry : oldTable) {
      if (entry != null && !entry.isDeleted) {
        insert(entry.key, entry.value);
      }
    }
  }

  @Override
  public V remove(K k) throws IllegalArgumentException {
    if (k == null || !has(k)) {
      throw new IllegalArgumentException();
    }
    int index = hash(k);
    int tmp = 0;
    while (table[index] != null && tmp++ < capacity) {
      if (!table[index].isDeleted && table[index].key.equals(k)) {
        table[index].isDeleted = true;
        size--;
        return table[index].value;
      }
      index = (index + 1) % capacity;
    }
    return null;
  }

  @Override
  public void put(K k, V v) throws IllegalArgumentException {
    if (k == null || !has(k)) {
      throw new IllegalArgumentException();
    }
    int index = hash(k);
    while (table[index] != null) {
      if (table[index].key.equals(k) && !table[index].isDeleted) {
        table[index].value = v;
        return;
      }
      index = (index + 1) % capacity;
    }
  }

  @Override
  public V get(K k) throws IllegalArgumentException {
    if (k == null || !has(k)) {
      throw new IllegalArgumentException();
    }
    int index = hash(k);
    int tmp = 0;
    while (tmp++ < capacity && table[index] != null) {
      if (!table[index].isDeleted && table[index].key.equals(k)) {
        return table[index].value;
      }
      index = (index + 1) % capacity;
    }
    return null;
  }

  @Override
  public boolean has(K k) {
    if (k == null) {
      return false;
    }
    int index = hash(k);
    int count = 0;
    while (count < capacity) {
      if (table[index] == null) {
        return false;
      } else if (!table[index].isDeleted && table[index].key.equals(k)) {
        return true;
      }

      index = (index + 1) % capacity;
      count++;
    }
    return false;
  }

  @Override
  public int size() {
    return size;
  }


  @Override
  public Iterator<K> iterator() {
    return new OpenAddressingIterator();
  }

  private class OpenAddressingIterator implements Iterator<K> {
    private int tmp;

    OpenAddressingIterator() {
      this.tmp = 0;
      while (tmp < capacity && (table[tmp] == null || table[tmp].isDeleted)) {
        tmp++;
      }
    }

    @Override
    public boolean hasNext() {
      return tmp < capacity;
    }

    @Override
    public K next() {
      if (!hasNext()) {
        throw new NoSuchElementException();
      }

      K key = table[tmp].key;
      do {
        tmp++;
      } while (tmp < capacity && (table[tmp] == null || table[tmp].isDeleted));
      return key;
    }
  }
}
