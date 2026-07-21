package com.customores.customores.model;

import com.customores.customores.CustomOresPlugin;
import com.customores.customores.manager.Manager;
import com.customores.customores.registry.Registry;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages CustomModelData for custom items.
 * Handles model registration, texture assignment, and resource pack generation.
 */
public class ModelManager extends Manager {
    
    private final Registry<String, CustomModel> modelRegistry;
    private final Map<Material, Integer> materialModelDataMap;
    private boolean enabled;
    private boolean autoGeneratePack;
    private String resourcePackName;
    
    /**
     * Creates a new ModelManager.
     *
     * @param plugin The plugin instance
     */
    public ModelManager(CustomOresPlugin plugin) {
        super(plugin);
        this.modelRegistry = new Registry<>("ModelRegistry", true);
        this.materialModelDataMap = new HashMap<>();
    }
    
    @Override
    public void initialize() {
        logger.info("Initializing ModelManager...");
        
        // Load settings from config
        enabled = plugin.getConfigManager().getMainConfig().getConfig()
            .getBoolean("custom-model-data.enabled", true);
        autoGeneratePack = plugin.getConfigManager().getMainConfig().getConfig()
            .getBoolean("custom-model-data.auto-generate-pack", false);
        resourcePackName = plugin.getConfigManager().getMainConfig().getConfig()
            .getString("custom-model-data.resource-pack-name", "CustomOres");
        
        // Register models from config
        registerModelsFromConfig();
        
        setEnabled(true);
        logger.info("ModelManager initialized successfully. Registered " + modelRegistry.size() + " models.");
    }
    
    @Override
    public void shutdown() {
        logger.info("Shutting down ModelManager...");
        
        materialModelDataMap.clear();
        modelRegistry.clear();
        setEnabled(false);
    }
    
    @Override
    public void reload() {
        logger.info("Reloading ModelManager...");
        
        // Reload settings
        enabled = plugin.getConfigManager().getMainConfig().getConfig()
            .getBoolean("custom-model-data.enabled", true);
        autoGeneratePack = plugin.getConfigManager().getMainConfig().getConfig()
            .getBoolean("custom-model-data.auto-generate-pack", false);
        resourcePackName = plugin.getConfigManager().getMainConfig().getConfig()
            .getString("custom-model-data.resource-pack-name", "CustomOres");
        
        // Clear and re-register models
        materialModelDataMap.clear();
        modelRegistry.clear();
        registerModelsFromConfig();
        
        logger.info("ModelManager reloaded successfully.");
    }
    
    /**
     * Registers models from the configuration file.
     */
    private void registerModelsFromConfig() {
        // Models will be registered from config in future stages
        // This is a placeholder for configuration-based registration
        logger.debug("Model registration from config will be implemented with model configuration.");
    }
    
    /**
     * Registers a custom model.
     *
     * @param model The model to register
     */
    public void registerModel(CustomModel model) {
        modelRegistry.register(model.getId(), model);
        materialModelDataMap.put(model.getBaseMaterial(), model.getCustomModelData());
        logger.debug("Registered model: " + model.getId() + " with CustomModelData: " + model.getCustomModelData());
    }
    
    /**
     * Unregisters a model.
     *
     * @param modelId The model ID
     */
    public void unregisterModel(String modelId) {
        CustomModel model = modelRegistry.get(modelId).orElse(null);
        if (model != null) {
            materialModelDataMap.remove(model.getBaseMaterial());
        }
        modelRegistry.unregister(modelId);
        logger.debug("Unregistered model: " + modelId);
    }
    
    /**
     * Gets a model by ID.
     *
     * @param modelId The model ID
     * @return The model, or null if not found
     */
    public CustomModel getModel(String modelId) {
        return modelRegistry.get(modelId).orElse(null);
    }
    
    /**
     * Gets all registered models.
     *
     * @return All models
     */
    public Set<CustomModel> getAllModels() {
        return new HashSet<>(modelRegistry.getValues());
    }
    
    /**
     * Applies CustomModelData to an ItemStack.
     *
     * @param item The ItemStack
     * @param modelId The model ID
     * @return The modified ItemStack
     */
    public ItemStack applyModel(ItemStack item, String modelId) {
        if (!enabled) return item;
        
        CustomModel model = getModel(modelId);
        if (model == null) return item;
        
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(model.getCustomModelData());
            item.setItemMeta(meta);
        }
        
        return item;
    }
    
    /**
     * Applies CustomModelData to an ItemStack.
     *
     * @param item The ItemStack
     * @param customModelData The CustomModelData value
     * @return The modified ItemStack
     */
    public ItemStack applyModel(ItemStack item, int customModelData) {
        if (!enabled) return item;
        
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(customModelData);
            item.setItemMeta(meta);
        }
        
        return item;
    }
    
    /**
     * Gets the CustomModelData for a material.
     *
     * @param material The material
     * @return The CustomModelData, or -1 if not found
     */
    public int getCustomModelData(Material material) {
        return materialModelDataMap.getOrDefault(material, -1);
    }
    
    /**
     * Checks if the model system is enabled.
     *
     * @return true if enabled
     */
    public boolean isEnabled() {
        return enabled;
    }
    
    /**
     * Checks if auto resource pack generation is enabled.
     *
     * @return true if enabled
     */
    public boolean isAutoGeneratePack() {
        return autoGeneratePack;
    }
    
    /**
     * Gets the resource pack name.
     *
     * @return The resource pack name
     */
    public String getResourcePackName() {
        return resourcePackName;
    }
    
    /**
     * Gets the model registry.
     *
     * @return The model registry
     */
    public Registry<String, CustomModel> getModelRegistry() {
        return modelRegistry;
    }
}
