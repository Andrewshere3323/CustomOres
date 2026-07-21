package com.customores.customores.weapon;

import org.bukkit.Material;

/**
 * A themed custom weapon.
 */
public class Weapon {

    private final String id;
    private final String name;
    private final String theme;
    private final Material baseMaterial;

    public Weapon(String id, String name, String theme, Material baseMaterial) {
        this.id = id;
        this.name = name;
        this.theme = theme;
        this.baseMaterial = baseMaterial;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTheme() {
        return theme;
    }

    public Material getBaseMaterial() {
        return baseMaterial;
    }
}
