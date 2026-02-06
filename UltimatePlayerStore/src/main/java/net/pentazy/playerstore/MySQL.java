package net.pentazy.playerstore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;

import org.bukkit.plugin.java.JavaPlugin;

public class MySQL {

    private static Connection conexao;

    public static synchronized void openConnection(JavaPlugin plugin) {
        try {
            String host = plugin.getConfig().getString("MYSQL.HOST");
            int port = plugin.getConfig().getInt("MYSQL.PORT");
            String user = plugin.getConfig().getString("MYSQL.USER");
            String password = plugin.getConfig().getString("MYSQL.PASSWORD");
            String database = "UltimatePlayerStore";

            conexao = DriverManager.getConnection(
                    "jdbc:mysql://" + host + ":" + port + "/" + database
                    + "?useSSL=false&autoReconnect=true&characterEncoding=UTF-8",
                    user, password);
        } catch (SQLException ex) {
            plugin.getLogger().log(Level.SEVERE, "Error opening MySQL connection!", ex);
        }
    }

    public static void closeConnection() {
        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
            }
        } catch (SQLException ex) {
            Main.getPlugin().getLogger().log(Level.WARNING, "Error closing MySQL connection", ex);
        }
    }

    public static Connection getConnection() {
        return conexao;
    }

    public static void executeUpdate(String sql, Object... params) {
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        } catch (SQLException ex) {
            Main.getPlugin().getLogger().log(Level.SEVERE, "Error executing update: " + sql, ex);
        }
    }

    public static void execute(String sql, Object... params) {
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.execute();
        } catch (SQLException ex) {
            Main.getPlugin().getLogger().log(Level.SEVERE, "Error executing statement: " + sql, ex);
        }
    }

    public static boolean containsPlayer(String playerName) {
        try (PreparedStatement ps = conexao.prepareStatement(
                "SELECT 1 FROM `StoreLocation` WHERE Player = ? LIMIT 1")) {
            ps.setString(1, playerName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            Main.getPlugin().getLogger().log(Level.SEVERE, "Error checking player in MySQL!", ex);
        }
        return false;
    }

    public static PreparedStatement prepareStatement(String statement) {
        try {
            return conexao.prepareStatement(statement);
        } catch (SQLException ex) {
            Main.getPlugin().getLogger().log(Level.SEVERE, "Error creating statement!", ex);
        }
        return null;
    }

    public static ResultSet query(String sql, Object... params) throws SQLException {
        PreparedStatement ps = conexao.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps.executeQuery();
    }
}
