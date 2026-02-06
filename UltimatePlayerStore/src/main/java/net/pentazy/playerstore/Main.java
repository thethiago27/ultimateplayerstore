package net.pentazy.playerstore;

import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import net.milkbowl.vault.economy.Economy;
import net.pentazy.commands.Store;
import net.pentazy.handlers.InventoryEvent;
import net.pentazy.handlers.chat.BroadcastStoreEvent;
import net.pentazy.handlers.chat.DeleteStoreEvent;
import net.pentazy.handlers.chat.SetFirstNameEvent;
import net.pentazy.handlers.chat.SetWelcomeEvent;
import net.pentazy.handlers.chat.UpdateNameStoreEvent;

public class Main extends JavaPlugin {

    public static Economy economy = null;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        registerEvents();
        registerCommands();

        MySQL.openConnection(this);
        MySQL.execute(
                "CREATE TABLE IF NOT EXISTS `StoreLocation` ("
                + "Player varchar(17), "
                + "X int, Y int, Z int, "
                + "WORLD_NAME varchar(255), "
                + "Welcome varchar(255), "
                + "Store_Name varchar(255))");

        setupEconomy();

        getLogger().info("UltimatePlayerStore v" + getDescription().getVersion() + " enabled!");
    }

    @Override
    public void onDisable() {
        MySQL.closeConnection();
        getLogger().info("UltimatePlayerStore disabled!");
    }

    private void registerEvents() {
        Bukkit.getServer().getPluginManager().registerEvents(new BroadcastStoreEvent(), this);
        Bukkit.getServer().getPluginManager().registerEvents(new DeleteStoreEvent(), this);
        Bukkit.getServer().getPluginManager().registerEvents(new SetFirstNameEvent(), this);
        Bukkit.getServer().getPluginManager().registerEvents(new SetWelcomeEvent(), this);
        Bukkit.getServer().getPluginManager().registerEvents(new UpdateNameStoreEvent(), this);
        Bukkit.getServer().getPluginManager().registerEvents(new InventoryEvent(), this);
    }

    private void registerCommands() {
        getCommand("store").setExecutor(new Store());
    }

    public static Main getPlugin() {
        return getPlugin(Main.class);
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }
}
