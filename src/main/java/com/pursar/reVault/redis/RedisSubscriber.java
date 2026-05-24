package com.pursar.reVault.redis;

import com.pursar.reVault.ReVault;
import io.lettuce.core.pubsub.RedisPubSubAdapter;

import java.util.UUID;

public class RedisSubscriber extends RedisPubSubAdapter<String, String> {

    private static final String KEY = "revault:update";

    private final ReVault plugin;

    public RedisSubscriber(ReVault plugin) {
        this.plugin = plugin;
    }

    @Override
    public void message(String channel, String message) {
        if (!KEY.equals(channel)) return;
        handleMessage(message);
    }

    private void handleMessage(String message) {
        String[] split = message.split(":");
        UUID uuid = UUID.fromString(split[0]);
        long value = Long.parseLong(split[1]);

        plugin.getEconomyService().messageListener(uuid, value);
    }
}
