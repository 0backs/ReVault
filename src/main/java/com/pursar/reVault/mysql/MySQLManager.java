package com.pursar.reVault.mysql;

import com.pursar.reVault.ReVault;
import com.pursar.reVault.config.ConfigManager;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.Getter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MySQLManager {

    private final ReVault plugin;
    private final ConfigManager configManager;

    @Getter
    private final HikariDataSource dataSource;

    public MySQLManager(ReVault plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.dataSource = new HikariDataSource(getHikari(configManager));
        init();
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) dataSource.close();
    }

    private void init() {
        String sql = """
            CREATE TABLE IF NOT EXISTS revault (
                player_uuid VARCHAR(36) NOT NULL PRIMARY KEY,
                balance BIGINT NOT NULL
            )
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private HikariConfig getHikari(ConfigManager configManager) {
        HikariConfig hikari = new HikariConfig();

        hikari.setDriverClassName("com.mysql.cj.jdbc.Driver");
        hikari.setJdbcUrl("jdbc:mysql://" +
                configManager.getMysqlHost() + ":" + configManager.getMysqlPort() +
                "/" + configManager.getMysqlName() + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8");
        hikari.setUsername(configManager.getMysqlUser());
        hikari.setPassword(configManager.getMysqlPassword());
        hikari.setMaximumPoolSize(configManager.getMysqlPoolSize());
        hikari.setPoolName("revault-pool");

        return hikari;
    }
}
