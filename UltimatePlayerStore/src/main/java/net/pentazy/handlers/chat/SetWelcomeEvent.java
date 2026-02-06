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

public class SetWelcomeEvent implements Listener {

    @EventHandler
    public void setWelcome(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        FileConfiguration config = Main.getPlugin().getConfig();
        PlayerStoreUtils playerStore = new PlayerStoreUtils();

        if (!playerStore.containsPlayerToSetWelcome(p.getUniqueId())) return;

        try {
            String welcomeMsg = ChatColor.translateAlternateColorCodes('&', e.getMessage());

            MySQL.executeUpdate(
                    "UPDATE `StoreLocation` SET `Welcome` = ? WHERE Player = ?",
                    welcomeMsg, p.getName());

            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.WELCOME-SUCESS-UPDATE")));

            playerStore.removePlayerToSetWelcome(p.getUniqueId());
            e.setCancelled(true);

        } catch (Exception el) {
            p.sendMessage(ChatColor.RED + "Error setting welcome message.");
            Main.getPlugin().getLogger().warning("Error setting welcome: " + el.getMessage());
            e.setCancelled(true);
        }
    }
}
