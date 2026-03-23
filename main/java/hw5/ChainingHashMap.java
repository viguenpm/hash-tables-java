package hw5;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class ChainingHashMap<K, V> implements Map<K, V> {
  private static final int[] PRIMES = {
      2, 5, 11, 23, 47, 97, 197, 397, 797, 1597, 3203, 6421, 12853,
      25717, 51437, 102877, 205759, 411527, 823117, 1646237,
      3292489, 6584983, 13169977
  };

  private Node<K,V>[] buckets;
  private int size;
  private int capacity;

  /**
   * Initializes an ChainingHashMap with default capacity and size.
   */
  @SuppressWarnings("unchecked")
  public ChainingHashMap() {
    this.size = 0;
    this.capacity = PRIMES[0];
    this.buckets = (Node<K,V>[]) new Node[this.capacity];
  }

  private static class Node<K,V> {
    K key;
    V value;
    Node<K,V> next;

    private Node(K key, V value) {
      this.key = key;
      this.value = value;
    }
  }

  @Override
  public void insert(K k, V v) throws IllegalArgumentException {
    if (k == null || has(k)) {
      throw new IllegalArgumentException();
    }
    growIfNeeded();
    int index = hash(k);
    Node<K, V> newNode = new Node<>(k, v);
    newNode.next = buckets[index];
    buckets[index] = newNode;
    size++;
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

  private int hash(K key) {
    return Math.abs(key.hashCode()) % capacity;
  }

  @SuppressWarnings("unchecked")
  private void reHash(int newCapacity) {
    capacity = newCapacity;
    Node<K, V>[] oldBuckets = buckets;
    buckets = (Node<K, V>[]) new Node[capacity];
    for (Node<K, V> head : oldBuckets) {
      Node<K, V> curr = head;
      while (curr != null) {
        Node<K, V> nextNode = curr.next;
        curr.next = buckets[hash(curr.key)];
        buckets[hash(curr.key)] = curr;
        curr = nextNode;
      }
    }
  }

  @Override
  public V remove(K k) throws IllegalArgumentException {
    if (k == null || !has(k)) {
      throw new IllegalArgumentException();
    }
    int index = hash(k);
    return unlinkNode(k, index);
  }

  private V unlinkNode(K k, int index) {
    Node<K, V> curr = buckets[index];
    Node<K, V> prev = null;

    while (curr != null) {
      if (curr.key.equals(k)) {
        if (prev != null) {
          prev.next = curr.next;
        } else {
          buckets[index] = curr.next;
        }
        size--;
        return curr.value;
      }
      prev = curr;
      curr = curr.next;
    }
    return null;
  }

  @Override
  public void put(K k, V v) throws IllegalArgumentException {
    if (k == null || !has(k)) {
      throw new IllegalArgumentException();
    }
    int index = hash(k);
    Node<K, V> curr = buckets[index];
    while (curr != null) {
      if (curr.key.equals(k)) {
        curr.value = v;
        return;
      }
      curr = curr.next;
    }
    Node<K, V> newNode = new Node<>(k, v);
    newNode.next = buckets[index];
    buckets[index] = newNode;
  }

  @Override
  public V get(K k) throws IllegalArgumentException {
    if (k == null || !has(k)) {
      throw new IllegalArgumentException();
    }
    Node<K, V> curr = buckets[hash(k)];
    while (curr != null) {
      if (curr.key.equals(k)) {
        return curr.value;
      }
      curr = curr.next;
    }
    return null;
  }

  @Override
  public boolean has(K k) {
    if (k == null) {
      return false;
    }
    Node<K, V> curr = buckets[hash(k)];
    while (curr != null) {
      if (curr.key.equals(k)) {
        return true;
      }
      curr = curr.next;
    }
    return false;
  }

  @Override
  public int size() {
    return size;
  }

  @Override
  public Iterator<K> iterator() {
    return new ChainingIterator();
  }

  private class ChainingIterator implements Iterator<K> {
    private Node<K, V> curr;
    private int tmp;

    ChainingIterator() {
      while (tmp < buckets.length && buckets[tmp] == null) {
        tmp++;
      }
      if (tmp < buckets.length) {
        curr = buckets[tmp];
      } else {
        curr = null;
      }
    }

    @Override
    public boolean hasNext() {
      return curr != null;
    }

    @Override
    public K next() {
      if (!hasNext()) {
        throw new NoSuchElementException();
      }
      K key = curr.key;
      curr = curr.next;
      if (curr == null) {
        do {
          tmp++;
        } while (tmp < buckets.length && buckets[tmp] == null);
        if (tmp < buckets.length) {
          curr = buckets[tmp];
        }
      }
      return key;
    }
  }
}
