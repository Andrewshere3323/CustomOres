package com.customores.customores.logging;

import org.bukkit.Bukkit;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Simple logger wrapper that prefixes all messages with the plugin name and
 * adds convenience {@code warn}, {@code error} and {@code debug} methods.
 *
 * <p>Extends {@link Logger} so it can be returned from
 * {@link org.bukkit.plugin.java.JavaPlugin#getLogger()} as a covariant type.</p>
 */
public class PluginLogger extends Logger {

    private static final String PREFIX = "[CustomOres] ";

    private final Logger handle = Bukkit.getLogger();
    private boolean debugEnabled;

    public PluginLogger() {
        super("CustomOres", null);
    }

    public void setDebugEnabled(boolean debugEnabled) {
        this.debugEnabled = debugEnabled;
    }

    public boolean isDebugEnabled() {
        return debugEnabled;
    }

    @Override
    public void info(String message) {
        handle.log(Level.INFO, PREFIX + message);
    }

    public void warn(String message) {
        handle.log(Level.WARNING, PREFIX + message);
    }

    public void error(String message) {
        handle.log(Level.SEVERE, PREFIX + message);
    }

    public void error(String message, Throwable throwable) {
        handle.log(Level.SEVERE, PREFIX + message, throwable);
    }

    public void debug(String message) {
        if (debugEnabled) {
            handle.log(Level.INFO, PREFIX + "[DEBUG] " + message);
        }
    }
}
