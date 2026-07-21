package com.customores.customores.ore;

/**
 * Global settings controlling where and whether custom ores generate.
 */
public class OreGenerationConfig {

    private final boolean enabled;
    private final String worldName;

    public OreGenerationConfig(boolean enabled, String worldName) {
        this.enabled = enabled;
        this.worldName = worldName;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getWorldName() {
        return worldName;
    }

    public boolean appliesTo(String world) {
        return enabled && worldName != null && worldName.equalsIgnoreCase(world);
    }
}
