package net.pentazy.handlers.chat;

import java.sql.SQLException;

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

public class DeleteStoreEvent implements Listener {

    @EventHandler
    public void deleteConfirm(AsyncPlayerChatEvent e) {
        PlayerStoreUtils playerStore = new PlayerStoreUtils();
        Player p = e.getPlayer();
        FileConfiguration config = Main.getPlugin().getConfig();

        if (!playerStore.containsPlayerToDeleteStore(p.getUniqueId())) return;

        e.setCancelled(true);

        if (e.getMessage().equalsIgnoreCase("confirm")) {
            try {
                MySQL.executeUpdate("DELETE FROM `StoreLocation` WHERE Player = ?", p.getName());

                p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                        config.getString("MENSAGENS.STORE-DELETED")));

                Bukkit.getScheduler().runTask(Main.getPlugin(), () -> {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                            "pex user " + p.getName() + " remove loja.delete");
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                            "pex user " + p.getName() + " remove loja.created");
                });

                playerStore.removePlayerToDeleteStore(p.getUniqueId());

            } catch (Exception e1) {
                p.sendMessage(ChatColor.RED + "Error deleting the store.");
                Main.getPlugin().getLogger().warning("Error deleting store: " + e1.getMessage());
            }
        } else {
            playerStore.removePlayerToDeleteStore(p.getUniqueId());
            p.sendMessage(ChatColor.RED + "Store deletion cancelled.");
        }
    }
}
