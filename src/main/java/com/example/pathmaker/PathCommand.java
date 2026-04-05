package com.example.pathmaker;

import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class PathCommand implements CommandExecutor, TabCompleter {

    private final PathSessionManager sessionManager;

    public PathCommand(PathSessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (args.length == 0) {
            sendUsage(player);
            return true;
        }

        String sub = args[0].toLowerCase();
        try {
            switch (sub) {
                case "start" -> {
                    if (args.length < 2) {
                        player.sendMessage(ChatColor.RED + "Usage: /pathmaker start <pathname>");
                        return true;
                    }
                    player.sendMessage(ChatColor.GREEN + sessionManager.start(player, args[1]));
                }
                case "stop" -> player.sendMessage(ChatColor.YELLOW + sessionManager.stop(player));
                case "resume" -> player.sendMessage(ChatColor.GREEN + sessionManager.resume(player));
                case "create" -> {
                    if (args.length < 2) {
                        player.sendMessage(ChatColor.RED + "Usage: /pathmaker create <pathname>");
                        return true;
                    }
                    player.sendMessage(ChatColor.GREEN + sessionManager.create(player, args[1]));
                }
                case "cancel" -> player.sendMessage(ChatColor.RED + sessionManager.cancel(player));
                case "status" -> player.sendMessage(ChatColor.AQUA + sessionManager.status(player).orElse("You do not have an active path."));
                default -> sendUsage(player);
            }
        } catch (IllegalArgumentException ex) {
            player.sendMessage(ChatColor.RED + ex.getMessage());
        } catch (IOException ex) {
            player.sendMessage(ChatColor.RED + "Failed to save the path file.");
            PathMaker.getInstance().getLogger().severe("Failed to save path: " + ex.getMessage());
        }

        return true;
    }

    private void sendUsage(Player player) {
        player.sendMessage(ChatColor.GOLD + "/pathmaker start <pathname>");
        player.sendMessage(ChatColor.GOLD + "/pathmaker stop");
        player.sendMessage(ChatColor.GOLD + "/pathmaker resume");
        player.sendMessage(ChatColor.GOLD + "/pathmaker create <pathname>");
        player.sendMessage(ChatColor.GOLD + "/pathmaker cancel");
        player.sendMessage(ChatColor.GOLD + "/pathmaker status");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> values = new ArrayList<>();
        if (args.length == 1) {
            values.add("start");
            values.add("stop");
            values.add("resume");
            values.add("create");
            values.add("cancel");
            values.add("status");
        }
        return values;
    }
}
