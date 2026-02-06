package net.pentazy.handlers.chat;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import net.pentazy.playerstore.Main;
import net.pentazy.playerstore.MySQL;
import net.pentazy.utils.PlayerStoreUtils;

public class UpdateNameStoreEvent implements Listener {

    @EventHandler
    public void updateName(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        FileConfiguration config = Main.getPlugin().getConfig();
        PlayerStoreUtils playerStore = new PlayerStoreUtils();

        if (!playerStore.containsPlayerToUpdateStoreName(p.getUniqueId())) return;

        try {
            String storeName = ChatColor.translateAlternateColorCodes('&', e.getMessage());

            MySQL.executeUpdate(
                    "UPDATE `StoreLocation` SET `Store_Name` = ? WHERE Player = ?",
                    storeName, p.getName());

            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.STORE-UPDATE-NAME")));
            p.sendMessage(storeName);

            playerStore.removePlayerToUpdateStoreName(p.getUniqueId());
            e.setCancelled(true);

        } catch (Exception el) {
            p.sendMessage(ChatColor.RED + "Error updating store name.");
            Main.getPlugin().getLogger().warning("Error updating store name: " + el.getMessage());
        }
    }
}
