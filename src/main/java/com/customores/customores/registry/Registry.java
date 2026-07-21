package com.customores.customores.registry;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A simple thread-safe key/value registry.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public class Registry<K, V> {

    private final String name;
    private final boolean allowOverwrite;
    private final Map<K, V> entries = new ConcurrentHashMap<>();

    public Registry(String name, boolean allowOverwrite) {
        this.name = name;
        this.allowOverwrite = allowOverwrite;
    }

    public void register(K key, V value) {
        if (!allowOverwrite && entries.containsKey(key)) {
            throw new IllegalStateException("Registry '" + name + "' already contains key: " + key);
        }
        entries.put(key, value);
    }

    public void unregister(K key) {
        entries.remove(key);
    }

    public Optional<V> get(K key) {
        return Optional.ofNullable(entries.get(key));
    }

    public boolean contains(K key) {
        return entries.containsKey(key);
    }

    public Collection<V> getValues() {
        return entries.values();
    }

    public Set<K> getKeys() {
        return entries.keySet();
    }

    public int size() {
        return entries.size();
    }

    public void clear() {
        entries.clear();
    }

    public String getName() {
        return name;
    }
}
