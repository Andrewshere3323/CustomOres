package com.customores.customores.theme;

import com.customores.customores.CustomOresPlugin;
import com.customores.customores.manager.Manager;
import com.customores.customores.registry.Registry;

import java.util.HashSet;
import java.util.Set;

/**
 * Manages visual themes. Themes are currently a lightweight scaffold that
 * armor/weapon features can build on.
 */
public class ThemeManager extends Manager {

    private final Registry<String, Theme> themeRegistry;

    public ThemeManager(CustomOresPlugin plugin) {
        super(plugin);
        this.themeRegistry = new Registry<>("ThemeRegistry", true);
    }

    @Override
    public void initialize() {
        logger.info("Initializing ThemeManager...");
        setEnabled(true);
        logger.info("ThemeManager initialized. Registered " + themeRegistry.size() + " themes.");
    }

    @Override
    public void shutdown() {
        themeRegistry.clear();
        setEnabled(false);
    }

    @Override
    public void reload() {
        themeRegistry.clear();
    }

    public void registerTheme(Theme theme) {
        themeRegistry.register(theme.getId(), theme);
    }

    public Theme getTheme(String id) {
        return themeRegistry.get(id).orElse(null);
    }

    public Set<Theme> getAllThemes() {
        return new HashSet<>(themeRegistry.getValues());
    }
}
