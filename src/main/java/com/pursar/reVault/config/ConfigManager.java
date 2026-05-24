package com.pursar.reVault.config;

import com.pursar.reVault.ReVault;
import lombok.Getter;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {

    private final ReVault plugin;
    private final FileConfiguration config;

    @Getter
    private String prefix;

    @Getter
    private String redisHost;
    @Getter
    private int redisPort;
    @Getter
    private String redisPassword;

    @Getter
    private String mysqlHost;
    @Getter
    private int mysqlPort;
    @Getter
    private String mysqlName;
    @Getter
    private String mysqlUser;
    @Getter
    private String mysqlPassword;
    @Getter
    private int mysqlPoolSize;

    public ConfigManager(ReVault plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
        loadConfig();
    }

    private void loadConfig() {
        this.prefix = config.getString("message.prefix");

        this.redisHost = config.getString("db.redis.host");
        this.redisPort = config.getInt("db.redis.port");
        this.redisPassword = config.getString("db.redis.password");

        this.mysqlHost = config.getString("db.mysql.host");
        this.mysqlPort = config.getInt("db.mysql.port");
        this.mysqlName = config.getString("db.mysql.name");
        this.mysqlUser = config.getString("db.mysql.user");
        this.mysqlPassword = config.getString("db.mysql.password");
        this.mysqlPoolSize = config.getInt("db.mysql.pool-size");
    }
}
