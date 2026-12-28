package com.solitarians.launchpads;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class SolitariansLaunchPads extends JavaPlugin implements Listener {
    private final Set<String> pads = new HashSet<>();
    private final Set<UUID> flying = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadPads();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("SolitariansLaunchPads enabled. Loaded " + pads.size() + " pad(s).");
    }

    @Override
    public void onDisable() {
        flying.clear();
        getLogger().info("SolitariansLaunchPads disabled.");
    }

    private void loadPads() {
        pads.clear();
        for (String key : getConfig().getStringList("pads")) {
            pads.add(key);
        }
    }

    private String key(Location location) {
        return location.getWorld().getName() + ";" + location.getBlockX() + ";" +
                location.getBlockY() + ";" + location.getBlockZ();
    }


    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getTo() == null) return;
        Player player = event.getPlayer();
        if (!player.isOnGround() || flying.contains(player.getUniqueId())) return;

        Location from = event.getFrom();
        Location to = event.getTo();
        Block fromPad = from.getBlock().getRelative(0, -1, 0);
        Block toPad = to.getBlock().getRelative(0, -1, 0);

        if (fromPad.getX() == toPad.getX()
                && fromPad.getY() == toPad.getY()
                && fromPad.getZ() == toPad.getZ()
                && fromPad.getWorld().equals(toPad.getWorld())) return;

        if (!pads.contains(key(toPad.getLocation()))) return;

        launch(player);
    }

    private void launch(Player player) {
        // Give a strong upward impulse only. No destination steering or teleporting:
        // players retain full control of their movement while airborne.
        Vector velocity = player.getVelocity();
        velocity.setY(getConfig().getDouble("launch-y", 1.35));
        player.setVelocity(velocity);
        player.sendMessage("§d§lLAUNCH! §7You are free to move wherever you want!");
        showParticles(player.getLocation());
    }

    private void showParticles(Location location) {
        if (!getConfig().getBoolean("particles.enabled", true)) return;
        int count = Math.max(1, getConfig().getInt("particles.count", 24));
        double spread = getConfig().getDouble("particles.spread", 0.45);
        Color violet = parseColor(getConfig().getString("particles.violet", "150,70,255"), Color.fromRGB(150, 70, 255));
        Color pink = parseColor(getConfig().getString("particles.pink", "255,90,205"), Color.fromRGB(255, 90, 205));
        location.getWorld().spawnParticle(Particle.DUST, location, count / 2, spread, spread, spread, 0,
                new Particle.DustOptions(violet, 1.6f));
        location.getWorld().spawnParticle(Particle.DUST, location, count / 2, spread, spread, spread, 0,
                new Particle.DustOptions(pink, 1.6f));
    }

    private Color parseColor(String raw, Color fallback) {
        try {
            String[] parts = raw.split(",");
            return Color.fromRGB(
                    Math.max(0, Math.min(255, Integer.parseInt(parts[0].trim()))),
                    Math.max(0, Math.min(255, Integer.parseInt(parts[1].trim()))),
                    Math.max(0, Math.min(255, Integer.parseInt(parts[2].trim())))
            );
        } catch (Exception ignored) {
            return fallback;
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("solitarianslaunchpads.admin")) {
            sender.sendMessage("§cYou do not have permission.");
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage("§d/launchpad set §7- Register the block below you.");
            sender.sendMessage("§d/launchpad power <number> §7- Change launch strength.");
            sender.sendMessage("§d/launchpad remove §7- Remove the pad below you.");
            sender.sendMessage("§d/launchpad reload §7- Reload configuration.");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "set" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Players only.");
                    return true;
                }
                Location block = player.getLocation().getBlock().getRelative(0, -1, 0).getLocation();
                String padKey = key(block);
                pads.add(padKey);
                getConfig().set("pads", pads.stream().toList());
                saveConfig();
                player.sendMessage("§d[LaunchPads] §aLaunch pad registered at " +
                        block.getBlockX() + ", " + block.getBlockY() + ", " + block.getBlockZ() + ".");
            }
            case "power" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /launchpad power <number>");
                    return true;
                }
                try {
                    double power = Double.parseDouble(args[1]);
                    if (power <= 0 || power > 5) throw new NumberFormatException();
                    getConfig().set("power", power);
                    saveConfig();
                    sender.sendMessage("§d[LaunchPads] §aLaunch power set to " + power + ".");
                } catch (NumberFormatException ex) {
                    sender.sendMessage("§cEnter a number greater than 0 and no more than 5.");
                }
            }
            case "remove" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Players only.");
                    return true;
                }
                Location block = player.getLocation().getBlock().getRelative(0, -1, 0).getLocation();
                boolean removed = pads.remove(key(block));
                getConfig().set("pads", pads.stream().toList());
                saveConfig();
                player.sendMessage(removed ? "§d[LaunchPads] §aLaunch pad removed." : "§cThere is no registered pad below you.");
            }
            case "reload" -> {
                reloadConfig();
                loadPads();
                sender.sendMessage("§d[LaunchPads] §aConfiguration reloaded.");
            }
            default -> sender.sendMessage("§cUnknown subcommand. Use /launchpad for help.");
        }
        return true;
    }
}
