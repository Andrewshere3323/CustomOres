package com.customores.customores.theme;

/**
 * A visual theme shared by armor sets and weapons (e.g. samurai, knight, dragon).
 */
public class Theme {

    private final String id;
    private final String name;
    private final String primaryColor;

    public Theme(String id, String name, String primaryColor) {
        this.id = id;
        this.name = name;
        this.primaryColor = primaryColor;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPrimaryColor() {
        return primaryColor;
    }
}
