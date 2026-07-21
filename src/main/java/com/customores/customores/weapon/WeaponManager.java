package com.customores.customores.weapon;

import com.customores.customores.CustomOresPlugin;
import com.customores.customores.manager.Manager;
import com.customores.customores.registry.Registry;

import java.util.HashSet;
import java.util.Set;

/**
 * Manages themed custom weapons. Scaffold for a future weapons feature; the
 * {@link com.customores.customores.model.ResourcePackGenerator} reads registered
 * weapons when generating the resource pack.
 */
public class WeaponManager extends Manager {

    private final Registry<String, Weapon> weaponRegistry;

    public WeaponManager(CustomOresPlugin plugin) {
        super(plugin);
        this.weaponRegistry = new Registry<>("WeaponRegistry", true);
    }

    @Override
    public void initialize() {
        logger.info("Initializing WeaponManager...");
        setEnabled(true);
        logger.info("WeaponManager initialized. Registered " + weaponRegistry.size() + " weapons.");
    }

    @Override
    public void shutdown() {
        weaponRegistry.clear();
        setEnabled(false);
    }

    @Override
    public void reload() {
        weaponRegistry.clear();
    }

    public void registerWeapon(Weapon weapon) {
        weaponRegistry.register(weapon.getId(), weapon);
    }

    public Weapon getWeapon(String id) {
        return weaponRegistry.get(id).orElse(null);
    }

    public Set<Weapon> getAllWeapons() {
        return new HashSet<>(weaponRegistry.getValues());
    }
}
