package com.customores.customores.armor;

import com.customores.customores.CustomOresPlugin;
import com.customores.customores.manager.Manager;
import com.customores.customores.registry.Registry;

import java.util.HashSet;
import java.util.Set;

/**
 * Manages themed custom armor sets. Scaffold for a future armor feature; the
 * {@link com.customores.customores.model.ResourcePackGenerator} reads registered
 * armor sets when generating the resource pack.
 */
public class ArmorManager extends Manager {

    private final Registry<String, ArmorSet> armorRegistry;

    public ArmorManager(CustomOresPlugin plugin) {
        super(plugin);
        this.armorRegistry = new Registry<>("ArmorRegistry", true);
    }

    @Override
    public void initialize() {
        logger.info("Initializing ArmorManager...");
        setEnabled(true);
        logger.info("ArmorManager initialized. Registered " + armorRegistry.size() + " armor sets.");
    }

    @Override
    public void shutdown() {
        armorRegistry.clear();
        setEnabled(false);
    }

    @Override
    public void reload() {
        armorRegistry.clear();
    }

    public void registerArmorSet(ArmorSet armorSet) {
        armorRegistry.register(armorSet.getId(), armorSet);
    }

    public ArmorSet getArmorSet(String id) {
        return armorRegistry.get(id).orElse(null);
    }

    public Set<ArmorSet> getAllArmorSets() {
        return new HashSet<>(armorRegistry.getValues());
    }
}
