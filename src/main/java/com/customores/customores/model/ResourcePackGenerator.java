package com.customores.customores.model;

import com.customores.customores.CustomOresPlugin;
import com.customores.customores.armor.ArmorManager;
import com.customores.customores.armor.ArmorSet;
import com.customores.customores.logging.PluginLogger;
import com.customores.customores.ore.CustomOre;
import com.customores.customores.ore.OreManager;
import com.customores.customores.theme.Theme;
import com.customores.customores.theme.ThemeManager;
import com.customores.customores.weapon.Weapon;
import com.customores.customores.weapon.WeaponManager;
import org.bukkit.Material;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Generates resource pack files for custom models.
 * Creates JSON files for models, pack.mcmeta and procedurally-drawn PNG textures.
 */
public class ResourcePackGenerator {
    
    private final CustomOresPlugin plugin;
    private final PluginLogger logger;
    private final File resourcePackFolder;
    
    /**
     * Creates a new ResourcePackGenerator.
     *
     * @param plugin The plugin instance
     */
    public ResourcePackGenerator(CustomOresPlugin plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.resourcePackFolder = new File(plugin.getDataFolder(), "resource_pack");
    }
    
    /**
     * Generates the complete resource pack.
     *
     * @return true if successful
     */
    public boolean generateResourcePack() {
        logger.info("Generating resource pack...");
        
        try {
            // Create folder structure
            createFolderStructure();
            
            // Generate pack.mcmeta
            generatePackMeta();
            
            // Generate model JSON files
            generateModelFiles();

            // Generate procedurally-drawn textures for the ore items
            generateOreTextures();

            // Generate the vanilla item overrides that map CustomModelData -> custom models
            generateBaseItemOverrides();
            
            // Generate texture documentation
            generateTextureDocumentation();
            
            logger.info("Resource pack generated successfully at: " + resourcePackFolder.getAbsolutePath());
            return true;
            
        } catch (IOException e) {
            logger.error("Failed to generate resource pack!", e);
            return false;
        }
    }
    
    /**
     * Creates the resource pack folder structure.
     *
     * @throws IOException If folder creation fails
     */
    private void createFolderStructure() throws IOException {
        resourcePackFolder.mkdirs();
        
        // Minecraft vanilla structure
        new File(resourcePackFolder, "assets/minecraft/textures").mkdirs();
        new File(resourcePackFolder, "assets/minecraft/models/item").mkdirs();
        
        // CustomOres structure
        new File(resourcePackFolder, "assets/customores/textures/armor").mkdirs();
        new File(resourcePackFolder, "assets/customores/textures/weapon").mkdirs();
        new File(resourcePackFolder, "assets/customores/textures/item").mkdirs();
        new File(resourcePackFolder, "assets/customores/models/item").mkdirs();
        new File(resourcePackFolder, "assets/customores/models/block").mkdirs();
    }
    
    /**
     * Generates the pack.mcmeta file.
     *
     * @throws IOException If file writing fails
     */
    private void generatePackMeta() throws IOException {
        File packMetaFile = new File(resourcePackFolder, "pack.mcmeta");
        
        // pack_format 34 corresponds to Minecraft 1.21 / 1.21.1
        String packMetaContent = "{\n" +
            "  \"pack\": {\n" +
            "    \"pack_format\": 34,\n" +
            "    \"description\": \"CustomOres Resource Pack\"\n" +
            "  }\n" +
            "}";
        
        try (FileWriter writer = new FileWriter(packMetaFile)) {
            writer.write(packMetaContent);
        }
    }
    
    /**
     * Generates model JSON files for all registered models.
     *
     * @throws IOException If file writing fails
     */
    private void generateModelFiles() throws IOException {
        // Generate models from ModelManager
        ModelManager modelManager = (ModelManager) plugin.getManagerRegistry()
            .get("ModelManager").orElse(null);
        
        if (modelManager != null) {
            Set<CustomModel> models = modelManager.getAllModels();
            for (CustomModel model : models) {
                generateModelJson(model);
            }
        }
        
        // Generate models for armor sets
        ArmorManager armorManager = (ArmorManager) plugin.getManagerRegistry()
            .get("ArmorManager").orElse(null);
        
        if (armorManager != null) {
            Set<ArmorSet> armorSets = armorManager.getAllArmorSets();
            for (ArmorSet armorSet : armorSets) {
                generateArmorModelJsons(armorSet);
            }
        }
        
        // Generate models for weapons
        WeaponManager weaponManager = (WeaponManager) plugin.getManagerRegistry()
            .get("WeaponManager").orElse(null);
        
        if (weaponManager != null) {
            Set<Weapon> weapons = weaponManager.getAllWeapons();
            for (Weapon weapon : weapons) {
                generateWeaponModelJson(weapon);
            }
        }
    }
    
    /**
     * Generates model JSON files for an armor set.
     *
     * @param armorSet The armor set
     * @throws IOException If file writing fails
     */
    private void generateArmorModelJsons(ArmorSet armorSet) throws IOException {
        String theme = armorSet.getTheme().toLowerCase().replace(" ", "_");
        
        // Generate models for each armor piece
        String[] pieces = {"helmet", "chestplate", "leggings", "boots"};
        for (String piece : pieces) {
            String modelName = theme + "_" + piece;
            generateThemedModelJson(modelName, "customores:item/armor/" + modelName);
        }
        
        logger.debug("Generated armor model files for: " + armorSet.getName());
    }
    
    /**
     * Generates a model JSON file for a weapon.
     *
     * @param weapon The weapon
     * @throws IOException If file writing fails
     */
    private void generateWeaponModelJson(Weapon weapon) throws IOException {
        String modelName = weapon.getId().toLowerCase().replace(" ", "_");
        generateThemedModelJson(modelName, "customores:item/weapon/" + modelName);
        logger.debug("Generated weapon model file: " + modelName + ".json");
    }
    
    /**
     * Generates a themed model JSON file.
     *
     * @param modelName The model name
     * @param texturePath The texture path
     * @throws IOException If file writing fails
     */
    private void generateThemedModelJson(String modelName, String texturePath) throws IOException {
        File modelFile = new File(resourcePackFolder, 
            "assets/customores/models/item/" + modelName + ".json");
        
        String modelContent = "{\n" +
            "  \"parent\": \"item/generated\",\n" +
            "  \"textures\": {\n" +
            "    \"layer0\": \"" + texturePath + "\"\n" +
            "  }\n" +
            "}";
        
        try (FileWriter writer = new FileWriter(modelFile)) {
            writer.write(modelContent);
        }
    }
    
    /**
     * Generates a model JSON file for a custom model.
     *
     * @param model The custom model
     * @throws IOException If file writing fails
     */
    private void generateModelJson(CustomModel model) throws IOException {
        String modelName = model.getId().toLowerCase().replace(" ", "_");
        File modelFile = new File(resourcePackFolder, 
            "assets/customores/models/item/" + modelName + ".json");
        
        String modelContent = "{\n" +
            "  \"parent\": \"item/generated\",\n" +
            "  \"textures\": {\n" +
            "    \"layer0\": \"customores:item/" + modelName + "\"\n" +
            "  }\n" +
            "}";
        
        try (FileWriter writer = new FileWriter(modelFile)) {
            writer.write(modelContent);
        }
        
        logger.debug("Generated model file: " + modelName + ".json");
    }

    /**
     * Procedurally draws and writes a PNG texture for each registered ore item.
     *
     * @throws IOException If image writing fails
     */
    private void generateOreTextures() throws IOException {
        OreManager oreManager = plugin.getOreManager();
        if (oreManager == null) {
            return;
        }

        File textureFolder = new File(resourcePackFolder, "assets/customores/textures/item");
        textureFolder.mkdirs();

        for (CustomOre ore : oreManager.getAllOres()) {
            String textureName = ore.getId().toLowerCase().replace(" ", "_");
            File textureFile = new File(textureFolder, textureName + ".png");
            BufferedImage image = createGemTexture(ore.getColor());
            ImageIO.write(image, "PNG", textureFile);
            logger.debug("Generated texture: " + textureName + ".png");
        }

        logger.info("Generated " + oreManager.getAllOres().size() + " ore item textures.");
    }

    /**
     * Draws a simple 16x16 gem icon in the given color.
     *
     * @param base The gem color
     * @return The generated image
     */
    private BufferedImage createGemTexture(Color base) {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();

        // Transparent background
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, 16, 16);
        g.setComposite(AlphaComposite.SrcOver);

        int[] xs = {8, 13, 8, 3};
        int[] ys = {2, 8, 14, 8};

        // Body
        g.setColor(base);
        g.fillPolygon(xs, ys, 4);

        // Highlight (upper-left facet)
        g.setColor(brighten(base, 60));
        g.fillPolygon(new int[]{8, 8, 3}, new int[]{2, 8, 8}, 3);

        // Shadow (lower-right facet)
        g.setColor(darken(base, 60));
        g.fillPolygon(new int[]{8, 13, 8}, new int[]{8, 8, 14}, 3);

        // Outline
        g.setColor(darken(base, 110));
        g.drawPolygon(xs, ys, 4);

        g.dispose();
        return image;
    }

    private Color brighten(Color c, int amount) {
        return new Color(
            Math.min(255, c.getRed() + amount),
            Math.min(255, c.getGreen() + amount),
            Math.min(255, c.getBlue() + amount));
    }

    private Color darken(Color c, int amount) {
        return new Color(
            Math.max(0, c.getRed() - amount),
            Math.max(0, c.getGreen() - amount),
            Math.max(0, c.getBlue() - amount));
    }

    /**
     * Generates the vanilla item model override files that map each base
     * material's CustomModelData values to the corresponding custom models.
     *
     * @throws IOException If file writing fails
     */
    private void generateBaseItemOverrides() throws IOException {
        ModelManager modelManager = plugin.getModelManager();
        if (modelManager == null) {
            return;
        }

        Map<Material, List<CustomModel>> byBase = new HashMap<>();
        for (CustomModel model : modelManager.getAllModels()) {
            byBase.computeIfAbsent(model.getBaseMaterial(), k -> new ArrayList<>()).add(model);
        }

        File overrideFolder = new File(resourcePackFolder, "assets/minecraft/models/item");
        overrideFolder.mkdirs();

        for (Map.Entry<Material, List<CustomModel>> entry : byBase.entrySet()) {
            String baseName = entry.getKey().name().toLowerCase();
            List<CustomModel> models = entry.getValue();
            models.sort((a, b) -> Integer.compare(a.getCustomModelData(), b.getCustomModelData()));

            StringBuilder sb = new StringBuilder();
            sb.append("{\n");
            sb.append("  \"parent\": \"item/generated\",\n");
            sb.append("  \"textures\": {\n");
            sb.append("    \"layer0\": \"item/").append(baseName).append("\"\n");
            sb.append("  },\n");
            sb.append("  \"overrides\": [\n");
            for (int i = 0; i < models.size(); i++) {
                CustomModel model = models.get(i);
                String modelName = model.getId().toLowerCase().replace(" ", "_");
                sb.append("    { \"predicate\": { \"custom_model_data\": ")
                    .append(model.getCustomModelData())
                    .append(" }, \"model\": \"customores:item/").append(modelName).append("\" }");
                sb.append(i < models.size() - 1 ? ",\n" : "\n");
            }
            sb.append("  ]\n");
            sb.append("}");

            File overrideFile = new File(overrideFolder, baseName + ".json");
            try (FileWriter writer = new FileWriter(overrideFile)) {
                writer.write(sb.toString());
            }
            logger.debug("Generated base override: " + baseName + ".json (" + models.size() + " overrides)");
        }
    }
    
    /**
     * Generates texture documentation file.
     * Lists all required texture files for the resource pack.
     *
     * @throws IOException If file writing fails
     */
    private void generateTextureDocumentation() throws IOException {
        File readmeFile = new File(resourcePackFolder, "TEXTURE_REQUIREMENTS.txt");
        
        StringBuilder content = new StringBuilder();
        content.append("CustomOres Resource Pack\n");
        content.append("========================\n\n");
        content.append("Ore item textures in assets/customores/textures/item/ are generated\n");
        content.append("automatically by the plugin. Armor and weapon textures below are\n");
        content.append("placeholders for the (optional) themed gear feature and must be added\n");
        content.append("manually if you enable it.\n\n");
        content.append("Texture files should be 16x16 pixels for items.\n\n");
        
        content.append("ARMOR TEXTURES (assets/customores/textures/armor/):\n");
        content.append("- <theme>_helmet.png / _chestplate.png / _leggings.png / _boots.png\n\n");
        
        content.append("WEAPON TEXTURES (assets/customores/textures/weapon/):\n");
        content.append("- <weapon_id>.png\n\n");
        
        content.append("Installation Instructions:\n");
        content.append("------------------------\n");
        content.append("1. Zip the entire resource_pack folder\n");
        content.append("2. Rename to CustomOres-Resource-Pack.zip\n");
        content.append("3. Host it and set resource-pack in server.properties (or use a client-side pack)\n");
        
        try (FileWriter writer = new FileWriter(readmeFile)) {
            writer.write(content.toString());
        }
        
        logger.info("Generated texture requirements documentation.");
    }
    
    /**
     * Gets the resource pack folder.
     *
     * @return The resource pack folder
     */
    public File getResourcePackFolder() {
        return resourcePackFolder;
    }
}
