package net.pentazy.handlers;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import net.pentazy.playerstore.Main;
import net.pentazy.utils.PlayerStoreUtils;

public class InventoryEvent implements Listener {

    @EventHandler
    public void inventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;

        Player p = (Player) e.getWhoClicked();
        PlayerStoreUtils playerStore = new PlayerStoreUtils();
        FileConfiguration config = Main.getPlugin().getConfig();

        if (!e.getView().getTitle().equalsIgnoreCase("Config")) return;

        e.setCancelled(true);

        if (e.getCurrentItem() == null || e.getCurrentItem().getType() == Material.AIR) {
            return;
        }

        if (e.getCurrentItem().getItemMeta() == null) return;

        String displayName = e.getCurrentItem().getItemMeta().getDisplayName();

        if (e.getSlot() == 20 && (ChatColor.GREEN + "Update Name").equals(displayName)) {
            p.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "Enter the new name of your store:");
            playerStore.addPlayerToUpdateStoreName(p.getUniqueId());
            p.closeInventory();
        }

        if (e.getSlot() == 21 && (ChatColor.GREEN + "Broadcast").equals(displayName)) {
            if (Main.economy.getBalance(p) < config.getInt("EXTRAS.BROADCAST.PRICE")) {
                p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                        config.getString("MENSAGENS.NO-MONEY")));
            } else {
                p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                        config.getString("MENSAGENS.BROADCAST-WARN")));
                playerStore.addPlayerToSendBroadcast(p.getUniqueId());
                Main.economy.withdrawPlayer(p, config.getInt("EXTRAS.BROADCAST.PRICE"));
            }
            p.closeInventory();
        }

        if (e.getSlot() == 22 && (ChatColor.GREEN + "Welcome").equals(displayName)) {
            p.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    config.getString("MENSAGENS.WELCOME-WARN")));
            playerStore.addPlayerToSetWelcome(p.getUniqueId());
            p.closeInventory();
        }
    }
}
