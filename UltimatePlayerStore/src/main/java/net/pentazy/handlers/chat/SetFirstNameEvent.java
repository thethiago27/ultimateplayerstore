package net.pentazy.handlers.chat;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import net.pentazy.playerstore.Main;
import net.pentazy.playerstore.MySQL;
import net.pentazy.utils.PlayerStoreUtils;

public class SetFirstNameEvent implements Listener {

    @EventHandler
    public void setName(AsyncPlayerChatEvent e) {
        PlayerStoreUtils playerStore = new PlayerStoreUtils();
        Player p = e.getPlayer();
        FileConfiguration config = Main.getPlugin().getConfig();

        if (!playerStore.containsFirstSetName(p.getUniqueId())) return;

        try {
            String storeName = ChatColor.translateAlternateColorCodes('&', e.getMessage());

            MySQL.executeUpdate(
                    "UPDATE `StoreLocation` SET `Store_Name` = ? WHERE Player = ?",
                    storeName, p.getName());

            playerStore.removeFirstSetName(p.getUniqueId());

            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.STORE-SAVED")));

            e.setCancelled(true);

            // Announce new store to all online players using native title API
            String title = ChatColor.GREEN + "[STORE]";
            String subtitle = storeName + ChatColor.GREEN + " was created";
            for (Player pn : Bukkit.getOnlinePlayers()) {
                pn.sendTitle(title, subtitle, 35, 30, 30);
            }

        } catch (Exception el) {
            p.sendMessage(ChatColor.RED + "Error setting store name.");
            Main.getPlugin().getLogger().warning("Error setting first name: " + el.getMessage());
        }
    }
}
