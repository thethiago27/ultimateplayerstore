package net.pentazy.commands;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import net.pentazy.playerstore.ActionBar;
import net.pentazy.playerstore.Main;
import net.pentazy.playerstore.MySQL;
import net.pentazy.utils.PlayerStoreUtils;

public class Store implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be run by a player.");
            return true;
        }

        Player p = (Player) sender;
        PlayerStoreUtils playerStore = new PlayerStoreUtils();
        FileConfiguration config = Main.getPlugin().getConfig();

        if (!cmd.getName().equalsIgnoreCase("store")) {
            return false;
        }

        if (args.length == 0) {
            p.sendMessage(ChatColor.RED + "/store [player]");
            return true;
        }

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("create")) {
                return handleCreate(p, playerStore, config);
            }

            if (args[0].equalsIgnoreCase("config")) {
                return handleConfig(p, config);
            }

            if (args[0].equalsIgnoreCase("uploc")) {
                return handleUpdateLocation(p, config);
            }

            if (args[0].equalsIgnoreCase("avalite")) {
                p.sendMessage(ChatColor.RED + "Use: /store avalite [player]");
                return true;
            }

            if (args[0].equalsIgnoreCase("delete")) {
                return handleDelete(p, playerStore, config);
            }
        }

        if (args.length >= 2 && args[0].equalsIgnoreCase("avalite")) {
            return handleTopStores(p);
        }

        // Visit another player's store
        return handleVisitStore(p, args[0], config);
    }

    private boolean handleCreate(Player p, PlayerStoreUtils playerStore, FileConfiguration config) {
        if (!p.hasPermission("playerstore.store.create")) {
            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.STORE-NO-PERM")));
            return true;
        }

        if (p.hasPermission("loja.created")) {
            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.STORE-ALREADY-CREATED")));
            return true;
        }

        MySQL.executeUpdate(
                "INSERT INTO `StoreLocation`(`Player`, `X`, `Y`, `Z`, `WORLD_NAME`) VALUES (?, ?, ?, ?, ?)",
                p.getName(),
                p.getLocation().getBlockX(),
                p.getLocation().getBlockY(),
                p.getLocation().getBlockZ(),
                p.getWorld().getName());

        p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                config.getString("MENSAGENS.STORE-LOCATION-WARN")));
        p.sendMessage(" ");
        p.sendMessage(ChatColor.YELLOW + "" + ChatColor.BOLD + "X:" + ChatColor.AQUA + " " + p.getLocation().getBlockX());
        p.sendMessage(ChatColor.YELLOW + "" + ChatColor.BOLD + "Y:" + ChatColor.AQUA + " " + p.getLocation().getBlockY());
        p.sendMessage(ChatColor.YELLOW + "" + ChatColor.BOLD + "Z:" + ChatColor.AQUA + " " + p.getLocation().getBlockZ());

        Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                "pex user " + p.getName() + " add loja.created");

        p.sendMessage(" ");
        p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                config.getString("MENSAGENS.STORE-SET-FIRST-NAME")));

        playerStore.firstSetName(p.getUniqueId());

        return true;
    }

    private boolean handleConfig(Player p, FileConfiguration config) {
        if (!p.hasPermission("playerstore.store.create")) {
            p.sendMessage(ChatColor.RED + "You dont have permission.");
            return true;
        }

        if (!p.hasPermission("loja.created")) {
            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.NO-STORE")));
            return true;
        }

        try (ResultSet rs = MySQL.query("SELECT * FROM `StoreLocation` WHERE Player = ?", p.getName())) {
            if (!rs.next()) {
                p.sendMessage(ChatColor.RED + "Store data not found.");
                return true;
            }

            Inventory loja = Bukkit.getServer().createInventory(p, 54, "Config");

            // Store name sign
            ItemStack placa = new ItemStack(Material.OAK_SIGN);
            ItemMeta metaplaca = placa.getItemMeta();
            String storeName = rs.getString("Store_Name");
            if (storeName == null) {
                metaplaca.setDisplayName(ChatColor.BOLD + "Unnamed store!");
            } else {
                metaplaca.setDisplayName(storeName);
            }
            metaplaca.setLore(Arrays.asList(" "));
            placa.setItemMeta(metaplaca);
            loja.setItem(4, placa);

            // Update name book
            ItemStack nome = new ItemStack(Material.WRITABLE_BOOK);
            ItemMeta metanome = nome.getItemMeta();
            metanome.setDisplayName(ChatColor.GREEN + "Update Name");
            metanome.setLore(Arrays.asList(" ", ChatColor.WHITE + "Update your store name."));
            nome.setItemMeta(metanome);
            loja.setItem(20, nome);

            // Broadcast diamond
            ItemStack broadcast = new ItemStack(Material.DIAMOND);
            ItemMeta metabroadcast = broadcast.getItemMeta();
            metabroadcast.setDisplayName(ChatColor.GREEN + "Broadcast");
            metabroadcast.setLore(Arrays.asList(
                    " ",
                    ChatColor.WHITE + "Send a broadcast from your store",
                    " ",
                    ChatColor.WHITE + "for all online players!",
                    " ",
                    ChatColor.YELLOW + "Price: " + config.getInt("EXTRAS.BROADCAST.PRICE")));
            broadcast.setItemMeta(metabroadcast);
            loja.setItem(21, broadcast);

            // Welcome map
            ItemStack mapa = new ItemStack(Material.MAP);
            ItemMeta metamapa = mapa.getItemMeta();
            metamapa.setDisplayName(ChatColor.GREEN + "Welcome");
            metamapa.setLore(Arrays.asList(
                    " ",
                    ChatColor.WHITE + "Add a message",
                    ChatColor.WHITE + "Welcome when someone",
                    ChatColor.WHITE + "enters your store!"));
            mapa.setItemMeta(metamapa);
            loja.setItem(22, mapa);

            p.openInventory(loja);

        } catch (SQLException e) {
            p.sendMessage(ChatColor.RED + "Error loading store config.");
            Main.getPlugin().getLogger().warning("SQL error in store config: " + e.getMessage());
        }

        return true;
    }

    private boolean handleUpdateLocation(Player p, FileConfiguration config) {
        if (!p.hasPermission("playerstore.store.create")) {
            p.sendMessage(ChatColor.RED + "You dont have permission.");
            return true;
        }

        if (!p.hasPermission("loja.created")) {
            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.NO-STORE")));
            return true;
        }

        MySQL.executeUpdate(
                "UPDATE `StoreLocation` SET X = ?, Y = ?, Z = ?, WORLD_NAME = ? WHERE Player = ?",
                p.getLocation().getBlockX(),
                p.getLocation().getBlockY(),
                p.getLocation().getBlockZ(),
                p.getWorld().getName(),
                p.getName());

        p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                config.getString("MENSAGENS.STORE-UPDATE-LOCATION")));
        p.sendMessage(ChatColor.YELLOW + "" + ChatColor.BOLD + "X:" + ChatColor.AQUA + " " + p.getLocation().getBlockX());
        p.sendMessage(ChatColor.YELLOW + "" + ChatColor.BOLD + "Y:" + ChatColor.AQUA + " " + p.getLocation().getBlockY());
        p.sendMessage(ChatColor.YELLOW + "" + ChatColor.BOLD + "Z:" + ChatColor.AQUA + " " + p.getLocation().getBlockZ());

        return true;
    }

    private boolean handleDelete(Player p, PlayerStoreUtils playerStore, FileConfiguration config) {
        if (!p.hasPermission("playerstore.store.create")) {
            p.sendMessage(ChatColor.RED + "You dont have permission.");
            return true;
        }

        if (!p.hasPermission("loja.created")) {
            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.NO-STORE")));
            return true;
        }

        playerStore.addPlayerToDeleteStore(p.getUniqueId());
        p.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "Enter " + ChatColor.GREEN + "'Confirm'" + ChatColor.GREEN + "" + ChatColor.BOLD + " to delete your store!");

        new BukkitRunnable() {
            int tempo = 30;

            @Override
            public void run() {
                --tempo;
                if (tempo > 0) {
                    if (playerStore.containsPlayerToDeleteStore(p.getUniqueId())) {
                        ActionBar.sendActionBarMessage(p,
                                ChatColor.GREEN + "You have " + ChatColor.YELLOW + tempo + "s " + ChatColor.GREEN + "to confirm");
                    } else {
                        cancel();
                    }
                } else {
                    cancel();
                    if (playerStore.containsPlayerToDeleteStore(p.getUniqueId())) {
                        p.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Store not deleted!");
                        playerStore.removePlayerToDeleteStore(p.getUniqueId());
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L);

        return true;
    }

    private boolean handleTopStores(Player p) {
        try (ResultSet rs = MySQL.query("SELECT * FROM `StoreLocation` ORDER BY Player ASC LIMIT 10")) {
            Inventory lojaTop = Bukkit.getServer().createInventory(p, 54, "Store Top");
            int i = 0;
            while (rs.next()) {
                ItemStack is = new ItemStack(Material.IRON_SWORD, 1);
                ItemMeta im = is.getItemMeta();
                im.setDisplayName(rs.getString("Player"));
                is.setItemMeta(im);
                lojaTop.setItem(i, is);
                i++;
            }
            p.openInventory(lojaTop);
        } catch (SQLException e) {
            Main.getPlugin().getLogger().warning("SQL error loading top stores: " + e.getMessage());
        }
        return true;
    }

    private boolean handleVisitStore(Player p, String targetName, FileConfiguration config) {
        if (targetName.equalsIgnoreCase(p.getName())) {
            p.sendMessage(ChatColor.RED + "You cannot visit your own store...");
            return true;
        }

        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.PLAYER-OFFLINE")));
            return true;
        }

        if (!target.hasPermission("loja.created")) {
            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.PLAYER-WITHOUT-SHOP")));
            return true;
        }

        try (ResultSet rs = MySQL.query("SELECT * FROM `StoreLocation` WHERE Player = ?", target.getName())) {
            if (!rs.next()) {
                p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                        config.getString("MENSAGENS.PLAYER-WITHOUT-SHOP")));
                return true;
            }

            double x = rs.getInt("X");
            double y = rs.getInt("Y");
            double z = rs.getInt("Z");

            p.teleport(new Location(Bukkit.getWorld(rs.getString("WORLD_NAME")), x, y, z));

            String welcomeMsg = rs.getString("Welcome");
            if (welcomeMsg == null) {
                p.sendMessage(ChatColor.GREEN + "You are entering the store of " + rs.getString("Player"));
            } else {
                p.sendMessage(welcomeMsg);
            }

            target.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.PLAYER-JOIN-STORE")
                            .replace("{player}", p.getName())));

        } catch (SQLException e) {
            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.PLAYER-WITHOUT-SHOP")));
        }

        return true;
    }
}
