package com.mrp.dao;

import com.mrp.util.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Data layer: user favorites (add, remove, list). */
public class FavoriteDAO {
    public static void add(int userId, int mediaId) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("INSERT INTO favorites(user_id,media_id) VALUES(?,?) ON CONFLICT DO NOTHING")) {
            ps.setInt(1, userId);
            ps.setInt(2, mediaId);
            ps.executeUpdate();
        }
    }

    public static void remove(int userId, int mediaId) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM favorites WHERE user_id=? AND media_id=?")) {
            ps.setInt(1, userId);
            ps.setInt(2, mediaId);
            ps.executeUpdate();
        }
    }

    public static List<Map<String,Object>> list(int userId) throws SQLException {
        String sql = ""
            + "SELECT m.id, m.title, m.media_type, m.release_year, m.avg_score "
            + "FROM favorites f JOIN media m ON m.id=f.media_id "
            + "WHERE f.user_id=? "
            + "ORDER BY f.created_at DESC";
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String,Object>> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(Map.of(
                        "id", rs.getInt("id"),
                        "title", rs.getString("title"),
                        "mediaType", rs.getString("media_type"),
                        "releaseYear", (Object) rs.getInt("release_year"),
                        "avgScore", rs.getDouble("avg_score")
                    ));
                }
                return list;
            }
        }
    }
}