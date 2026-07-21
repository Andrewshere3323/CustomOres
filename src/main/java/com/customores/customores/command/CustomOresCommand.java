package com.customores.customores.command;

import com.customores.customores.CustomOresPlugin;
import com.customores.customores.ore.CustomOre;
import com.customores.customores.ore.OreManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles the {@code /customores} command.
 */
public class CustomOresCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUB_COMMANDS = Arrays.asList("reload", "genpack", "list", "give");

    private final CustomOresPlugin plugin;

    public CustomOresCommand(CustomOresPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            send(sender, "Usage: /customores <reload|genpack|list|give>", NamedTextColor.YELLOW);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> handleReload(sender);
            case "genpack" -> handleGenPack(sender);
            case "list" -> handleList(sender);
            case "give" -> handleGive(sender, args);
            default -> send(sender, "Unknown subcommand. Use /customores <reload|genpack|list|give>",
                NamedTextColor.RED);
        }
        return true;
    }

    private void handleReload(CommandSender sender) {
        plugin.reloadAll();
        send(sender, "CustomOres reloaded.", NamedTextColor.GREEN);
    }

    private void handleGenPack(CommandSender sender) {
        boolean success = plugin.getResourcePackGenerator().generateResourcePack();
        if (success) {
            send(sender, "Resource pack generated at: plugins/CustomOres/resource_pack",
                NamedTextColor.GREEN);
        } else {
            send(sender, "Resource pack generation failed. Check the console.", NamedTextColor.RED);
        }
    }

    private void handleList(CommandSender sender) {
        OreManager oreManager = plugin.getOreManager();
        if (oreManager.getAllOres().isEmpty()) {
            send(sender, "No ores are registered.", NamedTextColor.YELLOW);
            return;
        }
        send(sender, "Registered ores:", NamedTextColor.GOLD);
        for (CustomOre ore : oreManager.getAllOres()) {
            send(sender, " - " + ore.getId() + " (block: " + ore.getBlockMaterial()
                + ", y " + ore.getMinY() + ".." + ore.getMaxY() + ")", NamedTextColor.GRAY);
        }
    }

    private void handleGive(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            send(sender, "Only players can use /customores give.", NamedTextColor.RED);
            return;
        }
        if (args.length < 2) {
            send(sender, "Usage: /customores give <ore> [amount]", NamedTextColor.YELLOW);
            return;
        }
        CustomOre ore = plugin.getOreManager().getOre(args[1].toLowerCase());
        if (ore == null) {
            send(sender, "Unknown ore: " + args[1], NamedTextColor.RED);
            return;
        }
        int amount = 1;
        if (args.length >= 3) {
            try {
                amount = Math.max(1, Math.min(64, Integer.parseInt(args[2])));
            } catch (NumberFormatException e) {
                send(sender, "Invalid amount: " + args[2], NamedTextColor.RED);
                return;
            }
        }
        ItemStack item = plugin.getOreManager().createOreItem(ore, amount);
        player.getInventory().addItem(item);
        send(sender, "Gave " + amount + "x " + ore.getId() + ".", NamedTextColor.GREEN);
    }

    private void send(CommandSender sender, String message, NamedTextColor color) {
        sender.sendMessage(Component.text("[CustomOres] " + message, color));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return SUB_COMMANDS.stream()
                .filter(s -> s.startsWith(args[0].toLowerCase()))
                .collect(Collectors.toList());
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            List<String> ids = new ArrayList<>();
            for (CustomOre ore : plugin.getOreManager().getAllOres()) {
                if (ore.getId().startsWith(args[1].toLowerCase())) {
                    ids.add(ore.getId());
                }
            }
            return ids;
        }
        return new ArrayList<>();
    }
}
