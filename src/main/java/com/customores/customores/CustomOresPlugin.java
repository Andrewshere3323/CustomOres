package com.customores.customores;

import com.customores.customores.armor.ArmorManager;
import com.customores.customores.command.CustomOresCommand;
import com.customores.customores.config.ConfigManager;
import com.customores.customores.logging.PluginLogger;
import com.customores.customores.manager.Manager;
import com.customores.customores.manager.ManagerRegistry;
import com.customores.customores.model.ModelManager;
import com.customores.customores.model.ResourcePackGenerator;
import com.customores.customores.ore.OreBreakListener;
import com.customores.customores.ore.OreGenerationListener;
import com.customores.customores.ore.OreManager;
import com.customores.customores.theme.ThemeManager;
import com.customores.customores.weapon.WeaponManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main entry point for the CustomOres plugin.
 */
public class CustomOresPlugin extends JavaPlugin {

    private PluginLogger pluginLogger;
    private ConfigManager configManager;
    private ManagerRegistry managerRegistry;
    private ResourcePackGenerator resourcePackGenerator;

    private ModelManager modelManager;
    private OreManager oreManager;

    @Override
    public void onEnable() {
        // Headless AWT so texture generation works on a server without a display.
        System.setProperty("java.awt.headless", "true");

        getLogger().info("Enabling CustomOres...");

        configManager = new ConfigManager(this);
        configManager.load();
        getLogger().setDebugEnabled(configManager.getMainConfig().getConfig().getBoolean("debug", false));

        managerRegistry = new ManagerRegistry();
        modelManager = new ModelManager(this);
        ThemeManager themeManager = new ThemeManager(this);
        ArmorManager armorManager = new ArmorManager(this);
        WeaponManager weaponManager = new WeaponManager(this);
        oreManager = new OreManager(this);

        managerRegistry.register(modelManager);
        managerRegistry.register(themeManager);
        managerRegistry.register(armorManager);
        managerRegistry.register(weaponManager);
        managerRegistry.register(oreManager);

        // ModelManager must initialize before OreManager registers its models.
        modelManager.initialize();
        themeManager.initialize();
        armorManager.initialize();
        weaponManager.initialize();
        oreManager.initialize();

        resourcePackGenerator = new ResourcePackGenerator(this);

        getServer().getPluginManager().registerEvents(
            new OreGenerationListener(this, oreManager), this);
        getServer().getPluginManager().registerEvents(
            new OreBreakListener(this, oreManager), this);

        PluginCommand command = getCommand("customores");
        if (command != null) {
            CustomOresCommand executor = new CustomOresCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        if (modelManager.isAutoGeneratePack()) {
            getLogger().info("Auto-generating resource pack...");
            resourcePackGenerator.generateResourcePack();
        }

        getLogger().info("CustomOres enabled.");
    }

    @Override
    public void onDisable() {
        if (managerRegistry != null) {
            for (Manager manager : managerRegistry.getAll()) {
                try {
                    manager.shutdown();
                } catch (Exception e) {
                    getLogger().error("Error shutting down " + manager.getName(), e);
                }
            }
        }
        getLogger().info("CustomOres disabled.");
    }

    /**
     * Reloads configuration and all managers.
     */
    public void reloadAll() {
        configManager.reload();
        getLogger().setDebugEnabled(configManager.getMainConfig().getConfig().getBoolean("debug", false));
        for (Manager manager : managerRegistry.getAll()) {
            try {
                manager.reload();
            } catch (Exception e) {
                getLogger().error("Error reloading " + manager.getName(), e);
            }
        }
    }

    @Override
    public PluginLogger getLogger() {
        if (pluginLogger == null) {
            pluginLogger = new PluginLogger();
        }
        return pluginLogger;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ManagerRegistry getManagerRegistry() {
        return managerRegistry;
    }

    public ResourcePackGenerator getResourcePackGenerator() {
        return resourcePackGenerator;
    }

    public ModelManager getModelManager() {
        return modelManager;
    }

    public OreManager getOreManager() {
        return oreManager;
    }
}
