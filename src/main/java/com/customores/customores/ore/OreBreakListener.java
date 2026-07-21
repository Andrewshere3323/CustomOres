package com.customores.customores.ore;

import com.customores.customores.CustomOresPlugin;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/**
 * Handles mining of custom ore blocks: identifies them via the chunk's
 * persistent data container and drops the matching custom item + experience.
 */
public class OreBreakListener implements Listener {

    private final CustomOresPlugin plugin;
    private final OreManager oreManager;

    public OreBreakListener(CustomOresPlugin plugin, OreManager oreManager) {
        this.plugin = plugin;
        this.oreManager = oreManager;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();

        int localX = block.getX() & 15;
        int localZ = block.getZ() & 15;

        PersistentDataContainer chunkData = block.getChunk().getPersistentDataContainer();
        String oreId = chunkData.get(
            oreManager.blockKey(localX, block.getY(), localZ), PersistentDataType.STRING);
        if (oreId == null) {
            return;
        }

        // This position is no longer a custom ore.
        chunkData.remove(oreManager.blockKey(localX, block.getY(), localZ));

        CustomOre ore = oreManager.getOre(oreId);
        if (ore == null) {
            return;
        }

        event.setDropItems(false);
        event.setExpToDrop(0);

        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        Location dropLocation = block.getLocation().add(0.5, 0.5, 0.5);
        ItemStack drop = oreManager.createOreItem(ore, 1);
        block.getWorld().dropItem(dropLocation, drop);

        if (ore.getXp() > 0) {
            event.setExpToDrop(ore.getXp());
        }
    }
}
