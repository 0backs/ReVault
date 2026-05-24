package com.pursar.reVault.redis;

import com.pursar.reVault.ReVault;
import com.pursar.reVault.config.ConfigManager;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.pubsub.StatefulRedisPubSubConnection;
import lombok.Getter;

public class RedisManager {

    private final ReVault plugin;
    private final ConfigManager configManager;
    private final RedisClient client;

    @Getter
    private final StatefulRedisPubSubConnection<String, String> pubConnection;
    @Getter
    private final StatefulRedisPubSubConnection<String, String> subConnection;

    public RedisManager(ReVault plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();

        String password = configManager.getRedisPassword();

        RedisURI uri = RedisURI.builder()
                .withHost(configManager.getRedisHost())
                .withPort(configManager.getRedisPort())
                .withPassword((password == null || password.isBlank()) ? null : password.toCharArray())
                .build();

        this.client = RedisClient.create(uri);
        this.pubConnection = client.connectPubSub();
        this.subConnection = client.connectPubSub();
    }

    public void close() {
        if (pubConnection != null) pubConnection.close();
        if (subConnection != null) subConnection.close();
        if (client != null) client.shutdown();
    }
}
