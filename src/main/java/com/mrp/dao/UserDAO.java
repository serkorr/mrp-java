package com.mrp.dao;

import com.mrp.model.User;
import com.mrp.util.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Data layer: user persistence and profile/leaderboard queries. */
public class UserDAO {
    public static void insert(String username, String passwordHash) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("INSERT INTO users(username,password_hash) VALUES(?,?)")) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.executeUpdate();
        }
    }

    public static Optional<User> findByUsername(String username) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("SELECT id, username, password_hash FROM users WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.id = rs.getInt("id");
                    u.username = rs.getString("username");
                    u.password = rs.getString("password_hash");
                    return Optional.of(u);
                }
                return Optional.empty();
            }
        }
    }

    public static User profile(String username) throws SQLException {
        String sql = ""
            + "SELECT u.id, u.username, "
            + "COALESCE(COUNT(r.id),0) AS total_ratings, "
            + "COALESCE(AVG(r.stars)::float,0) AS avg_score, "
            + "("
            + "  SELECT split_part(m.genres, ',', 1) "
            + "  FROM media m "
            + "  JOIN ratings r2 ON r2.media_id = m.id AND r2.user_id = u.id "
            + "  GROUP BY m.genres "
            + "  ORDER BY COUNT(*) DESC "
            + "  LIMIT 1"
            + ") AS favorite_genre "
            + "FROM users u "
            + "LEFT JOIN ratings r ON r.user_id = u.id "
            + "WHERE u.username=? "
            + "GROUP BY u.id, u.username";

        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                User u = new User();
                u.id = rs.getInt("id");
                u.username = rs.getString("username");
                u.totalRatings = rs.getInt("total_ratings");
                u.averageScore = rs.getDouble("avg_score");
                u.favoriteGenre = rs.getString("favorite_genre");
                return u;
            }
        }
    }

    public static List<Map<String, Object>> leaderboard() throws SQLException {
        String sql = "SELECT username, rating_count FROM leaderboard";
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Map<String, Object>> list = new ArrayList<>();
            while (rs.next()) {
                list.add(Map.<String, Object>of(
                    "username", rs.getString("username"),
                    "rating_count", rs.getInt("rating_count")
                ));
            }
            return list;
        }
    }
}