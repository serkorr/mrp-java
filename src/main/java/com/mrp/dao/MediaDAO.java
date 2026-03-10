package com.mrp.dao;

import com.mrp.model.Media;
import com.mrp.util.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Data layer: media CRUD, search/filter/sort, and average score updates. */
public class MediaDAO {
    public static int insert(int creatorId, Media m) throws SQLException {
        String sql = "INSERT INTO media(creator_user_id,title,description,media_type,release_year,age_restriction,genres) VALUES(?,?,?,?,?,?,?) RETURNING id";
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, creatorId);
            ps.setString(2, m.title);
            ps.setString(3, m.description);
            ps.setString(4, m.mediaType);
            if (m.releaseYear != null) ps.setInt(5, m.releaseYear); else ps.setNull(5, Types.INTEGER);
            if (m.ageRestriction != null) ps.setInt(6, m.ageRestriction); else ps.setNull(6, Types.INTEGER);
            ps.setString(7, m.genres);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static Media get(int id) throws SQLException {
        String sql = ""
            + "SELECT m.*, u.username AS creator_username "
            + "FROM media m JOIN users u ON u.id=m.creator_user_id "
            + "WHERE m.id=?";
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Media m = map(rs);
                m.creatorUsername = rs.getString("creator_username");
                return m;
            }
        }
    }

    public static void update(int id, Media m) throws SQLException {
        String sql = "UPDATE media SET title=?, description=?, media_type=?, release_year=?, age_restriction=?, genres=?, updated_at=NOW() WHERE id=?";
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.title);
            ps.setString(2, m.description);
            ps.setString(3, m.mediaType);
            if (m.releaseYear != null) ps.setInt(4, m.releaseYear); else ps.setNull(4, Types.INTEGER);
            if (m.ageRestriction != null) ps.setInt(5, m.ageRestriction); else ps.setNull(5, Types.INTEGER);
            ps.setString(6, m.genres);
            ps.setInt(7, id);
            ps.executeUpdate();
        }
    }

    public static void delete(int id) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM media WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public static boolean isCreator(int mediaId, int userId) throws SQLException {
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM media WHERE id=? AND creator_user_id=?")) {
            ps.setInt(1, mediaId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public static List<Media> search(String title, String mediaType, String genre,
                                     Integer year, Integer ageMin, Integer ageMax,
                                     Double minScore, String sort) throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT m.*, u.username AS creator_username FROM media m JOIN users u ON u.id=m.creator_user_id WHERE 1=1");
        java.util.List<Object> params = new ArrayList<>();
        if (title != null && !title.isBlank()) { sb.append(" AND LOWER(m.title) LIKE ?"); params.add("%"+title.toLowerCase()+"%"); }
        if (mediaType != null && !mediaType.isBlank()) { sb.append(" AND m.media_type = ?"); params.add(mediaType); }
        if (genre != null && !genre.isBlank()) { sb.append(" AND m.genres ILIKE ?"); params.add("%"+genre+"%"); }
        if (year != null) { sb.append(" AND m.release_year = ?"); params.add(year); }
        if (ageMin != null) { sb.append(" AND m.age_restriction >= ?"); params.add(ageMin); }
        if (ageMax != null) { sb.append(" AND m.age_restriction <= ?"); params.add(ageMax); }
        if (minScore != null) { sb.append(" AND m.avg_score >= ?"); params.add(minScore); }

        if ("title".equalsIgnoreCase(sort)) sb.append(" ORDER BY m.title ASC");
        else if ("year".equalsIgnoreCase(sort)) sb.append(" ORDER BY m.release_year DESC NULLS LAST");
        else if ("score".equalsIgnoreCase(sort)) sb.append(" ORDER BY m.avg_score DESC");
        else sb.append(" ORDER BY m.id DESC");

        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sb.toString())) {
            for (int i=0;i<params.size();i++) ps.setObject(i+1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                java.util.List<Media> list = new ArrayList<>();
                while (rs.next()) {
                    Media m = map(rs);
                    m.creatorUsername = rs.getString("creator_username");
                    list.add(m);
                }
                return list;
            }
        }
    }

    public static void updateAverageScore(int mediaId) throws SQLException {
        String sql = "UPDATE media SET avg_score = COALESCE((SELECT AVG(stars) FROM ratings WHERE media_id=? AND confirmed), 0), updated_at=NOW() WHERE id=?";
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mediaId);
            ps.setInt(2, mediaId);
            ps.executeUpdate();
        }
    }

    private static Media map(ResultSet rs) throws SQLException {
        Media m = new Media();
        m.id = rs.getInt("id");
        m.creatorUserId = rs.getInt("creator_user_id");
        m.title = rs.getString("title");
        m.description = rs.getString("description");
        m.mediaType = rs.getString("media_type");
        int y = rs.getInt("release_year"); m.releaseYear = rs.wasNull()?null:y;
        int a = rs.getInt("age_restriction"); m.ageRestriction = rs.wasNull()?null:a;
        m.genres = rs.getString("genres");
        m.avgScore = rs.getDouble("avg_score");
        return m;
    }
}