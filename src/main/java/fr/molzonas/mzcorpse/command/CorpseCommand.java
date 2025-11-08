package fr.molzonas.mzcorpse.command;

import fr.molzonas.mzcorpse.MZCorpse;
import fr.molzonas.mzcorpse.manager.CorpseManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CorpseCommand implements CommandExecutor, TabCompleter {
    private final MZCorpse plugin;
    private final CorpseManager corpses;

    public CorpseCommand(MZCorpse plugin, CorpseManager corpses) {
        this.plugin = plugin;
        this.corpses = corpses;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§7Usage: /" + label + " <spawn|clear|clearall|reload>");
            return true;
        }
        return switch (args[0].toLowerCase()) {
            case "spawn" -> commandSpawn(sender, args);
            case "clear" -> commandClear(sender, args);
            case "clearall" -> commandClearAll(sender);
            case "reload" -> commandReload(sender);
            default -> {
                sender.sendMessage("§7Usage: /" + label + " <spawn|clear|clearall|reload>");
                yield true;
            }
        };
    }

    private boolean commandSpawn(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("In-game only.");
            return true;
        }
        String skin = args.length >= 2 ? args[1] : p.getName();
        long ttl = args.length >= 3 ? parseLong(args[2], plugin.getConfig().getLong("corpse-ttl-seconds", 300))
                : plugin.getConfig().getLong("corpse-ttl-seconds", 300);
        CorpseManager.PoseMode pose = corpses.resolveDefaultPose(plugin.getConfig());
        boolean hide = plugin.getConfig().getBoolean("hide-nameplate", true);
        Location loc = p.getLocation();
        corpses.spawnCorpse(loc, skin, ttl, pose, hide);
        sender.sendMessage("§aCorpse spawned (skin=§e" + skin + "§a, ttl=§e" + ttl + "s§a).");
        return true;
    }

    private boolean commandClear(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p2)) {
            sender.sendMessage("In-game only.");
            return true;
        }
        double radius = args.length >= 2 ? parseDouble(args[1], plugin.getConfig().getDouble("default-clear-radius", 32.0))
                : plugin.getConfig().getDouble("default-clear-radius", 32.0);
        int removed = corpses.clearInRadius(p2.getWorld(), p2.getLocation(), radius);
        sender.sendMessage("§e" + removed + " §7corpses removed (§e" + (int) radius + "§7 blocks).");
        return true;
    }

    private boolean commandClearAll(CommandSender sender) {
        int removed = corpses.despawnAll();
        sender.sendMessage("§e" + removed + " §7corpses removed.");
        return true;
    }

    private boolean commandReload(CommandSender sender) {
        plugin.reloadConfig();
        sender.sendMessage("§Configuration reloaded.");
        return true;
    }

    private long parseLong(String s, long def) {
        try {
            return Long.parseLong(s);
        } catch (Exception ignored) {
            return def;
        }
    }

    private double parseDouble(String s, double def) {
        try {
            return Double.parseDouble(s);
        } catch (Exception ignored) {
            return def;
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        List<String> list = new ArrayList<>();
        if (!(commandSender instanceof Player)) return list;
        if (args.length == 1) {
            list.add("spawn");
            list.add("clear");
            list.add("clearall");
            list.add("reload");
            list.sort(String.CASE_INSENSITIVE_ORDER);
        } else if (args.length == 2 && "spawn".equalsIgnoreCase(args[0])) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                list.add(p.getName());
            }
            list.sort(String.CASE_INSENSITIVE_ORDER);
        } else if (args.length == 2 && "clear".equalsIgnoreCase(args[0])) {
            list.add("5");
            list.add("10");
            list.add("50");
            list.add("100");
        }
        return list;
    }
}