package com.mrp.service;

import com.mrp.dao.MediaDAO;
import com.mrp.dao.UserDAO;
import com.mrp.model.Media;
import com.mrp.util.DB;

import java.sql.*;
import java.util.*;

/**
 * Service layer: content recommendations based on genre similarity to highly rated media.
 */
public class RecommendationService {
    public List<Media> recommendFor(String username) throws Exception {
        var u = UserDAO.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("no such user"));
        Set<String> likedGenres = new HashSet<>();
        try (Connection c = DB.get();
             PreparedStatement ps = c.prepareStatement("SELECT m.genres FROM ratings r JOIN media m ON m.id=r.media_id WHERE r.user_id=? AND r.stars >= 4")) {
            ps.setInt(1, u.id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String[] parts = rs.getString(1).split(",");
                    for (String g : parts) likedGenres.add(g.trim().toLowerCase());
                }
            }
        }
        List<Media> all = MediaDAO.search(null,null,null,null,null,null,null,"score");
        List<Media> rec = new ArrayList<>();
        for (Media m : all) {
            if (m.genres == null) continue;
            for (String g : m.genres.split(",")) {
                if (likedGenres.contains(g.trim().toLowerCase())) { rec.add(m); break; }
            }
        }
        return rec.size()>20 ? rec.subList(0, 20) : rec;
    }
}
