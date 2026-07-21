package com.customores.customores.manager;

import com.customores.customores.CustomOresPlugin;
import com.customores.customores.logging.PluginLogger;

/**
 * Base class for all managers. A manager owns a slice of plugin functionality
 * and follows a simple {@code initialize} / {@code reload} / {@code shutdown}
 * lifecycle driven by {@link CustomOresPlugin}.
 */
public abstract class Manager {

    protected final CustomOresPlugin plugin;
    protected final PluginLogger logger;
    private boolean enabled;

    protected Manager(CustomOresPlugin plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
    }

    /** Called once when the plugin enables. */
    public abstract void initialize();

    /** Called once when the plugin disables. */
    public abstract void shutdown();

    /** Called when the configuration is reloaded. */
    public abstract void reload();

    protected void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** The manager name, used as its registry key. */
    public String getName() {
        return getClass().getSimpleName();
    }
}
