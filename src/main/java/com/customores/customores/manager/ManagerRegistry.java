package com.customores.customores.manager;

import com.customores.customores.registry.Registry;

import java.util.Collection;
import java.util.Optional;

/**
 * Holds all registered {@link Manager} instances, keyed by their name.
 */
public class ManagerRegistry {

    private final Registry<String, Manager> registry = new Registry<>("ManagerRegistry", true);

    public void register(Manager manager) {
        registry.register(manager.getName(), manager);
    }

    public Optional<Manager> get(String name) {
        return registry.get(name);
    }

    public Collection<Manager> getAll() {
        return registry.getValues();
    }

    public void clear() {
        registry.clear();
    }

    public int size() {
        return registry.size();
    }
}
