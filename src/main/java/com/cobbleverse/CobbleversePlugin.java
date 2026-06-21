package com.cobbleverse;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class CobbleversePlugin extends JavaPlugin implements CommandExecutor {

    private final Map<UUID, String> starterChoices = new HashMap<>();
    private final Map<UUID, Integer> playerLevels = new HashMap<>();
    private final Map<UUID, Integer> playerExp = new HashMap<>();
    private final Map<UUID, Integer> battleCooldowns = new HashMap<>();

    @Override
    public void onEnable() {
        getLogger().info("Cobbleverse plugin enabled.");
        getCommand("cobbleverse").setExecutor(this);
    }

    private void giveStarterReward(Player player, String starter) {
        if (starter.equalsIgnoreCase("fire")) {
            player.getInventory().addItem(new ItemStack(org.bukkit.Material.BLAZE_POWDER));
            player.sendMessage(ChatColor.YELLOW + "You received a Fire starter token.");
        } else if (starter.equalsIgnoreCase("water")) {
            player.getInventory().addItem(new ItemStack(org.bukkit.Material.WATER_BUCKET));
            player.sendMessage(ChatColor.AQUA + "You received a Water starter token.");
        } else {
            player.getInventory().addItem(new ItemStack(org.bukkit.Material.OAK_SAPLING));
            player.sendMessage(ChatColor.GREEN + "You received a Grass starter token.");
        }
    }

    @Override
    public void onDisable() {
        getLogger().info("Cobbleverse plugin disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("starter")) {
            handleStarterCommand(player, args);
            return true;
        }

        if (args[0].equalsIgnoreCase("status")) {
            showStatus(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("battle")) {
            handleBattleCommand(player);
            return true;
        }

        player.sendMessage(ChatColor.RED + "Unknown command. Use /cobbleverse help.");
        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage(ChatColor.GREEN + "Cobbleverse commands:");
        player.sendMessage(ChatColor.YELLOW + "/cobbleverse help" + ChatColor.WHITE + " - show this help");
        player.sendMessage(ChatColor.YELLOW + "/cobbleverse starter <fire|water|grass>" + ChatColor.WHITE + " - choose your starter");
        player.sendMessage(ChatColor.YELLOW + "/cobbleverse status" + ChatColor.WHITE + " - check your current progress");
        player.sendMessage(ChatColor.YELLOW + "/cobbleverse battle" + ChatColor.WHITE + " - start a simple battle test");
    }

    private void handleStarterCommand(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Usage: /cobbleverse starter <fire|water|grass>");
            return;
        }

        String choice = args[1].toLowerCase();
        if (!Arrays.asList("fire", "water", "grass").contains(choice)) {
            player.sendMessage(ChatColor.RED + "Invalid starter. Choose fire, water, or grass.");
            return;
        }

        starterChoices.put(player.getUniqueId(), choice);
        playerLevels.putIfAbsent(player.getUniqueId(), 1);
        playerExp.putIfAbsent(player.getUniqueId(), 0);

        player.sendMessage(ChatColor.GREEN + "You chose the " + ChatColor.GOLD + choice + ChatColor.GREEN + " starter!");
        player.sendMessage(ChatColor.YELLOW + "Your adventure begins now.");
        giveStarterReward(player, choice);
    }

    private void showStatus(Player player) {
        UUID id = player.getUniqueId();
        int level = playerLevels.getOrDefault(id, 1);
        int exp = playerExp.getOrDefault(id, 0);
        String starter = starterChoices.getOrDefault(id, "none");

        player.sendMessage(ChatColor.GREEN + "Cobbleverse status:");
        player.sendMessage(ChatColor.YELLOW + "Starter: " + ChatColor.WHITE + starter);
        player.sendMessage(ChatColor.YELLOW + "Level: " + ChatColor.WHITE + level);
        player.sendMessage(ChatColor.YELLOW + "EXP: " + ChatColor.WHITE + exp);
    }

    private void handleBattleCommand(Player player) {
        UUID id = player.getUniqueId();

        if (!starterChoices.containsKey(id)) {
            player.sendMessage(ChatColor.RED + "You need to choose a starter first.");
            return;
        }

        if (battleCooldowns.containsKey(id)) {
            player.sendMessage(ChatColor.RED + "You are still in battle cooldown.");
            return;
        }

        int currentLevel = playerLevels.getOrDefault(id, 1);
        int newExp = playerExp.getOrDefault(id, 0) + 10;
        playerExp.put(id, newExp);

        if (newExp >= currentLevel * 20) {
            int nextLevel = currentLevel + 1;
            playerLevels.put(id, nextLevel);
            player.sendMessage(ChatColor.GOLD + "You leveled up to level " + nextLevel + "!");
        }

        battleCooldowns.put(id, 1);
        player.sendMessage(ChatColor.GREEN + "Battle test complete.");
        player.sendMessage(ChatColor.YELLOW + "You gained 10 EXP.");
        showStatus(player);
    }
}
