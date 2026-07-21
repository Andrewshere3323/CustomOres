package com.customores.customores.armor;

/**
 * A themed set of custom armor pieces (helmet, chestplate, leggings, boots).
 */
public class ArmorSet {

    private final String id;
    private final String name;
    private final String theme;

    public ArmorSet(String id, String name, String theme) {
        this.id = id;
        this.name = name;
        this.theme = theme;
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
}
