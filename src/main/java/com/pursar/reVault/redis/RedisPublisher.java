package com.pursar.reVault.redis;

import io.lettuce.core.pubsub.api.sync.RedisPubSubCommands;

public class RedisPublisher {

    private final RedisPubSubCommands<String, String> commands;

    public RedisPublisher(RedisPubSubCommands<String, String> commands) {
        this.commands = commands;
    }

    public void publish(String channel, String message) {
        commands.publish(channel, message);
    }
}
