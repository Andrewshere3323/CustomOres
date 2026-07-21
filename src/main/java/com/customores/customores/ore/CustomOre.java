package com.customores.customores.ore;

import org.bukkit.Material;

import java.awt.Color;
import java.util.List;

/**
 * Definition of a single custom ore: how it looks in the world, what it drops,
 * and how it generates.
 */
public class CustomOre {

    private final String id;
    private final String displayName;
    private final Material blockMaterial;
    private final Material dropMaterial;
    private final int customModelData;
    private final Color color;
    private final int minY;
    private final int maxY;
    private final int veinSize;
    private final int veinsPerChunk;
    private final double spawnChance;
    private final int xp;
    private final List<Material> replaceable;

    public CustomOre(String id, String displayName, Material blockMaterial, Material dropMaterial,
                     int customModelData, Color color, int minY, int maxY, int veinSize,
                     int veinsPerChunk, double spawnChance, int xp, List<Material> replaceable) {
        this.id = id;
        this.displayName = displayName;
        this.blockMaterial = blockMaterial;
        this.dropMaterial = dropMaterial;
        this.customModelData = customModelData;
        this.color = color;
        this.minY = minY;
        this.maxY = maxY;
        this.veinSize = veinSize;
        this.veinsPerChunk = veinsPerChunk;
        this.spawnChance = spawnChance;
        this.xp = xp;
        this.replaceable = replaceable;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getBlockMaterial() {
        return blockMaterial;
    }

    public Material getDropMaterial() {
        return dropMaterial;
    }

    public int getCustomModelData() {
        return customModelData;
    }

    public Color getColor() {
        return color;
    }

    public int getMinY() {
        return minY;
    }

    public int getMaxY() {
        return maxY;
    }

    public int getVeinSize() {
        return veinSize;
    }

    public int getVeinsPerChunk() {
        return veinsPerChunk;
    }

    public double getSpawnChance() {
        return spawnChance;
    }

    public int getXp() {
        return xp;
    }

    public List<Material> getReplaceable() {
        return replaceable;
    }
}
