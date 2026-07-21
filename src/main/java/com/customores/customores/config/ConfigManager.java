package com.customores.customores.config;

import com.customores.customores.CustomOresPlugin;

/**
 * Owns the plugin's configuration files.
 */
public class ConfigManager {

    private final CustomOresPlugin plugin;
    private MainConfig mainConfig;

    public ConfigManager(CustomOresPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        mainConfig = new MainConfig(plugin, "config.yml");
        mainConfig.load();
    }

    public void reload() {
        if (mainConfig != null) {
            mainConfig.reload();
        } else {
            load();
        }
    }

    public MainConfig getMainConfig() {
        return mainConfig;
    }
}
