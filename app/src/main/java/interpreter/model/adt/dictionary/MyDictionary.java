package interpreter.model.adt.dictionary;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V>{
    private final Map<K, V> map;

    public MyDictionary()
    {
        this.map = new HashMap<>();
    }

    @Override
    public synchronized void put(K key, V value) {
        this.map.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if (!isDefined(key))
            throw new ADTException("Key " + key + " is not defined!");
        this.map.put(key, value);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!isDefined(key))
            throw new ADTException("Key " + key + " is not defined!");
        return this.map.get(key);
    }

    @Override
    public synchronized boolean isDefined(K key) {
        return this.map.containsKey(key);
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if (!isDefined(key))
            throw new ADTException("Key " + key + " is not defined!");
        this.map.remove(key);
    }

    @Override
    public synchronized Map<K, V> getContent() {
        return this.map;
    }

    @Override
    public synchronized String toString() {
        return this.map.toString();
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(this.map);
    }

    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K,V> newDictionary = new MyDictionary<>();
        for (K key: map.keySet())
        {
            newDictionary.put(key, map.get(key));
        }
        return newDictionary;
    }
}
