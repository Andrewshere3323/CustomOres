package com.customores.customores.model;

import org.bukkit.Material;
import org.bukkit.Sound;

/**
 * Represents a custom model with CustomModelData.
 * Used for custom armor, weapons, ores, and items.
 */
public class CustomModel {
    
    private final String id;
    private final String name;
    private final Material baseMaterial;
    private final int customModelData;
    private final String texturePath;
    private final String modelPath;
    private final Sound equipSound;
    private final boolean animated;
    private final int animationSpeed;
    
    /**
     * Creates a new CustomModel.
     *
     * @param id The model ID
     * @param name The model name
     * @param baseMaterial The base Minecraft material
     * @param customModelData The CustomModelData value
     * @param texturePath The texture path in resource pack
     * @param modelPath The model JSON path in resource pack
     * @param equipSound The sound when equipped
     * @param animated Whether the model is animated
     * @param animationSpeed The animation speed in ticks
     */
    public CustomModel(String id, String name, Material baseMaterial, int customModelData,
                      String texturePath, String modelPath, Sound equipSound,
                      boolean animated, int animationSpeed) {
        this.id = id;
        this.name = name;
        this.baseMaterial = baseMaterial;
        this.customModelData = customModelData;
        this.texturePath = texturePath;
        this.modelPath = modelPath;
        this.equipSound = equipSound;
        this.animated = animated;
        this.animationSpeed = animationSpeed;
    }
    
    /**
     * Gets the model ID.
     *
     * @return The ID
     */
    public String getId() {
        return id;
    }
    
    /**
     * Gets the model name.
     *
     * @return The name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Gets the base material.
     *
     * @return The base material
     */
    public Material getBaseMaterial() {
        return baseMaterial;
    }
    
    /**
     * Gets the CustomModelData value.
     *
     * @return The CustomModelData
     */
    public int getCustomModelData() {
        return customModelData;
    }
    
    /**
     * Gets the texture path.
     *
     * @return The texture path
     */
    public String getTexturePath() {
        return texturePath;
    }
    
    /**
     * Gets the model path.
     *
     * @return The model path
     */
    public String getModelPath() {
        return modelPath;
    }
    
    /**
     * Gets the equip sound.
     *
     * @return The equip sound
     */
    public Sound getEquipSound() {
        return equipSound;
    }
    
    /**
     * Checks if the model is animated.
     *
     * @return true if animated
     */
    public boolean isAnimated() {
        return animated;
    }
    
    /**
     * Gets the animation speed.
     *
     * @return The animation speed in ticks
     */
    public int getAnimationSpeed() {
        return animationSpeed;
    }
}
