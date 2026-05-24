package com.pursar.reVault.mysql;

import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MySQLRepository {

    private final HikariDataSource dataSource;

    public MySQLRepository(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(UUID uuid, long balance) {
        String sql = """
            INSERT INTO revault (player_uuid, balance)
            VALUES (?, ?)
            ON DUPLICATE KEY UPDATE
            balance = VALUES(balance)
            """;

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, uuid.toString());
            ps.setLong(2, balance);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public long load(UUID uuid) {
        String sql = "SELECT balance FROM revault WHERE player_uuid = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong("balance");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0L;
    }

    public Map<UUID, Long> loadAll() {
        String sql = "SELECT player_uuid, balance FROM revault";
        Map<UUID, Long> result = new ConcurrentHashMap<>();

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                UUID uuid = UUID.fromString(rs.getString("player_uuid"));
                long balance = rs.getLong("balance");
                result.put(uuid, balance);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return result;
    }
}
