package com.pursar.reVault;

import com.pursar.reVault.config.ConfigManager;
import com.pursar.reVault.mysql.MySQLManager;
import com.pursar.reVault.mysql.MySQLRepository;
import com.pursar.reVault.redis.RedisManager;
import com.pursar.reVault.redis.RedisPublisher;
import com.pursar.reVault.redis.RedisSubscriber;
import com.pursar.reVault.service.EconomyService;
import com.pursar.reVault.vault.VaultImpl;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class ReVault extends JavaPlugin {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .build();

    @Getter
    private static ReVault instance;

    @Getter
    private ConfigManager configManager;

    @Getter
    private RedisManager redisManager;
    @Getter
    private RedisPublisher redisPublisher;
    @Getter
    private RedisSubscriber redisSubscriber;

    @Getter
    private MySQLManager mysqlManager;
    @Getter
    private MySQLRepository mysqlRepository;

    @Getter
    private EconomyService economyService;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        instance = this;
        configManager = new ConfigManager(this);

        redisManager = new RedisManager(this);
        redisPublisher = new RedisPublisher(redisManager.getPubConnection().sync());
        redisSubscriber = new RedisSubscriber(this);
        redisManager.getSubConnection().addListener(redisSubscriber);
        redisManager.getSubConnection().sync().subscribe("revault:update");

        mysqlManager = new MySQLManager(this);
        mysqlRepository = new MySQLRepository(mysqlManager.getDataSource());

        economyService = new EconomyService(this);

        getServer().getServicesManager().register(
                Economy.class,
                new VaultImpl(economyService),
                this,
                ServicePriority.Highest
        );

        economyService.load();
        Bukkit.getConsoleSender().sendMessage(getComp(configManager.getPrefix() + "플러그인이 활성화 되었습니다."));
    }

    @Override
    public void onDisable() {
        economyService.save();
        redisManager.close();
        mysqlManager.close();
        Bukkit.getConsoleSender().sendMessage(getComp(configManager.getPrefix() + "플러그인이 비활성화 되었습니다."));
    }

    public static Component getComp(String value) {
        return SERIALIZER.deserialize(value);
    }
}
