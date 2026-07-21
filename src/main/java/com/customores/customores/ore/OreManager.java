package com.customores.customores.ore;

import com.customores.customores.CustomOresPlugin;
import com.customores.customores.manager.Manager;
import com.customores.customores.model.CustomModel;
import com.customores.customores.model.ModelManager;
import com.customores.customores.registry.Registry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Loads custom ore definitions from config, registers their item models with the
 * {@link ModelManager}, and exposes helpers used by the generation/break listeners.
 */
public class OreManager extends Manager {

    private final Registry<String, CustomOre> oreRegistry;
    private OreGenerationConfig generationConfig;

    public OreManager(CustomOresPlugin plugin) {
        super(plugin);
        this.oreRegistry = new Registry<>("OreRegistry", true);
    }

    @Override
    public void initialize() {
        logger.info("Initializing OreManager...");
        loadFromConfig();
        setEnabled(true);
        logger.info("OreManager initialized. Registered " + oreRegistry.size()
            + " ores for world '" + generationConfig.getWorldName() + "'.");
    }

    @Override
    public void shutdown() {
        oreRegistry.clear();
        setEnabled(false);
    }

    @Override
    public void reload() {
        oreRegistry.clear();
        loadFromConfig();
    }

    private void loadFromConfig() {
        var config = plugin.getConfigManager().getMainConfig().getConfig();

        boolean genEnabled = config.getBoolean("generation.enabled", true);
        String world = config.getString("generation.world", "world");
        this.generationConfig = new OreGenerationConfig(genEnabled, world);

        ModelManager modelManager = getModelManager();

        ConfigurationSection oresSection = config.getConfigurationSection("ores");
        if (oresSection == null) {
            logger.warn("No 'ores' section found in config.yml; no ores will generate.");
            return;
        }

        for (String id : oresSection.getKeys(false)) {
            ConfigurationSection s = oresSection.getConfigurationSection(id);
            if (s == null) {
                continue;
            }
            try {
                CustomOre ore = parseOre(id, s);
                oreRegistry.register(id, ore);

                if (modelManager != null) {
                    CustomModel model = new CustomModel(
                        ore.getId(),
                        ore.getDisplayName(),
                        ore.getDropMaterial(),
                        ore.getCustomModelData(),
                        "customores:item/" + ore.getId(),
                        "customores:item/" + ore.getId(),
                        null,
                        false,
                        0
                    );
                    modelManager.registerModel(model);
                }
                logger.debug("Loaded ore '" + id + "'.");
            } catch (IllegalArgumentException e) {
                logger.error("Failed to load ore '" + id + "': " + e.getMessage());
            }
        }
    }

    private CustomOre parseOre(String id, ConfigurationSection s) {
        Material blockMaterial = matchMaterial(s.getString("block-material"), "block-material", id);
        Material dropMaterial = matchMaterial(s.getString("drop-material"), "drop-material", id);
        String displayName = s.getString("display-name", id);
        int cmd = s.getInt("custom-model-data", 1);
        Color color = parseColor(s.getString("color", "#FFFFFF"));
        int minY = s.getInt("min-y", -64);
        int maxY = s.getInt("max-y", 60);
        int veinSize = Math.max(1, s.getInt("vein-size", 4));
        int veinsPerChunk = Math.max(0, s.getInt("veins-per-chunk", 3));
        double spawnChance = s.getDouble("spawn-chance", 0.3);
        int xp = Math.max(0, s.getInt("xp", 0));

        List<Material> replaceable = new ArrayList<>();
        for (String name : s.getStringList("replaceable")) {
            Material m = Material.matchMaterial(name);
            if (m != null) {
                replaceable.add(m);
            }
        }
        if (replaceable.isEmpty()) {
            replaceable.add(Material.STONE);
            replaceable.add(Material.DEEPSLATE);
        }

        return new CustomOre(id, displayName, blockMaterial, dropMaterial, cmd, color,
            minY, maxY, veinSize, veinsPerChunk, spawnChance, xp, replaceable);
    }

    private Material matchMaterial(String name, String field, String oreId) {
        if (name == null) {
            throw new IllegalArgumentException("Missing '" + field + "' for ore '" + oreId + "'.");
        }
        Material material = Material.matchMaterial(name);
        if (material == null) {
            throw new IllegalArgumentException("Unknown material '" + name + "' for '" + field + "'.");
        }
        return material;
    }

    private Color parseColor(String hex) {
        try {
            return Color.decode(hex.startsWith("#") ? hex : "#" + hex);
        } catch (NumberFormatException e) {
            return Color.WHITE;
        }
    }

    public ModelManager getModelManager() {
        return (ModelManager) plugin.getManagerRegistry().get("ModelManager").orElse(null);
    }

    public OreGenerationConfig getGenerationConfig() {
        return generationConfig;
    }

    public CustomOre getOre(String id) {
        return oreRegistry.get(id).orElse(null);
    }

    public Set<CustomOre> getAllOres() {
        return new HashSet<>(oreRegistry.getValues());
    }

    /**
     * Builds the item that a custom ore drops (or that {@code /customores give}
     * hands out), with its CustomModelData and colored display name applied.
     */
    public ItemStack createOreItem(CustomOre ore, int amount) {
        ItemStack item = new ItemStack(ore.getDropMaterial(), amount);
        ModelManager modelManager = getModelManager();
        if (modelManager != null) {
            item = modelManager.applyModel(item, ore.getId());
        } else {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setCustomModelData(ore.getCustomModelData());
                item.setItemMeta(meta);
            }
        }

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            Component name = LegacyComponentSerializer.legacyAmpersand()
                .deserialize(ore.getDisplayName())
                .decoration(TextDecoration.ITALIC, false);
            meta.displayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }

    /**
     * NamespacedKey identifying a placed custom ore block within a chunk's
     * persistent data container. Stores the ore id at that local position.
     */
    public NamespacedKey blockKey(int localX, int y, int localZ) {
        String yPart = y < 0 ? "n" + (-y) : Integer.toString(y);
        return new NamespacedKey(plugin, "ore." + localX + "." + yPart + "." + localZ);
    }

    /**
     * NamespacedKey marking a chunk as already processed by the ore generator.
     */
    public NamespacedKey processedKey() {
        return new NamespacedKey(plugin, "processed");
    }
}
