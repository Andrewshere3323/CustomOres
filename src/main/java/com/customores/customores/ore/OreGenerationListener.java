package com.customores.customores.ore;

import com.customores.customores.CustomOresPlugin;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkPopulateEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Injects custom ores into newly generated chunks of the configured world.
 *
 * <p>Because the target world uses the Iris generator (which replaces vanilla
 * world generation), ores are placed by post-processing each chunk once after it
 * is populated rather than through a vanilla {@code BlockPopulator}. Placed ore
 * positions are recorded in the chunk's persistent data container so the break
 * listener can identify them reliably.</p>
 */
public class OreGenerationListener implements Listener {

    private final CustomOresPlugin plugin;
    private final OreManager oreManager;

    public OreGenerationListener(CustomOresPlugin plugin, OreManager oreManager) {
        this.plugin = plugin;
        this.oreManager = oreManager;
    }

    @EventHandler
    public void onChunkPopulate(ChunkPopulateEvent event) {
        OreGenerationConfig genConfig = oreManager.getGenerationConfig();
        if (genConfig == null || !genConfig.appliesTo(event.getWorld().getName())) {
            return;
        }

        Chunk chunk = event.getChunk();
        PersistentDataContainer chunkData = chunk.getPersistentDataContainer();
        if (chunkData.has(oreManager.processedKey(), PersistentDataType.BYTE)) {
            return;
        }

        World world = event.getWorld();
        int worldMinY = world.getMinHeight();
        int worldMaxY = world.getMaxHeight() - 1;

        int totalPlaced = 0;
        for (CustomOre ore : oreManager.getAllOres()) {
            for (int vein = 0; vein < ore.getVeinsPerChunk(); vein++) {
                if (ThreadLocalRandom.current().nextDouble() > ore.getSpawnChance()) {
                    continue;
                }
                totalPlaced += placeVein(chunk, ore, worldMinY, worldMaxY);
            }
        }

        chunkData.set(oreManager.processedKey(), PersistentDataType.BYTE, (byte) 1);

        if (totalPlaced > 0) {
            plugin.getLogger().debug("Placed " + totalPlaced + " custom ore blocks in chunk ["
                + chunk.getX() + ", " + chunk.getZ() + "].");
        }
    }

    private int placeVein(Chunk chunk, CustomOre ore, int worldMinY, int worldMaxY) {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        int minY = Math.max(ore.getMinY(), worldMinY);
        int maxY = Math.min(ore.getMaxY(), worldMaxY);
        if (minY > maxY) {
            return 0;
        }

        int x = random.nextInt(16);
        int z = random.nextInt(16);
        int y = random.nextInt(minY, maxY + 1);

        int placed = 0;
        int attempts = 0;
        int maxAttempts = ore.getVeinSize() * 6;

        while (placed < ore.getVeinSize() && attempts < maxAttempts) {
            attempts++;

            Block block = chunk.getBlock(x, y, z);
            if (ore.getReplaceable().contains(block.getType())) {
                block.setType(ore.getBlockMaterial(), false);
                chunk.getPersistentDataContainer().set(
                    oreManager.blockKey(x, y, z), PersistentDataType.STRING, ore.getId());
                placed++;
            }

            x = clamp(x + random.nextInt(3) - 1, 0, 15);
            z = clamp(z + random.nextInt(3) - 1, 0, 15);
            y = clamp(y + random.nextInt(3) - 1, minY, maxY);
        }

        return placed;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
