package com.pursar.reVault.service;

import com.pursar.reVault.ReVault;
import com.pursar.reVault.mysql.MySQLRepository;
import com.pursar.reVault.redis.RedisPublisher;
import org.bukkit.Bukkit;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EconomyService {

    private final ReVault plugin;
    private final RedisPublisher redisPublisher;
    private final MySQLRepository mysqlRepository;
    private final Map<UUID, Long> cache;

    public EconomyService(ReVault plugin) {
        this.plugin = plugin;
        this.redisPublisher = plugin.getRedisPublisher();
        this.mysqlRepository = plugin.getMysqlRepository();
        this.cache = new ConcurrentHashMap<>();
    }

    public void load() {
        cache.putAll(mysqlRepository.loadAll());
    }

    public void save() {
        cache.forEach(mysqlRepository::save);
    }

    public synchronized void messageListener(UUID uuid, long balance) {
        cache.put(uuid, balance);
    }

    public boolean isExist(UUID uuid) {
        return cache.containsKey(uuid);
    }

    public boolean initBalance(UUID uuid) {
        if (isExist(uuid)) return false;

        cache.put(uuid, 0L);
        return true;
    }

    public long setBalance(UUID uuid, long balance) {
        cache.put(uuid, balance);
        changeCache(uuid, balance);
        return balance;
    }

    public long addBalance(UUID uuid, long balance) {
        long value = cache.merge(uuid, balance, Long::sum);
        changeCache(uuid, value);
        return value;
    }

    public long subBalance(UUID uuid, long balance) {
        long value = cache.merge(uuid, -balance, Long::sum);
        changeCache(uuid, value);
        return value;
    }

    public long getBalance(UUID uuid) {
        return cache.getOrDefault(uuid, 0L);
    }

    public boolean hasBalance(UUID uuid, long balance) {
        return getBalance(uuid) >= balance;
    }

    private void changeCache(UUID uuid, long balance) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            redisPublisher.publish("revault:update", uuid + ":" + balance);
            mysqlRepository.save(uuid, balance);
        });
    }
}
