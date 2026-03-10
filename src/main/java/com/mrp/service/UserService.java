package com.mrp.service;

import com.mrp.dao.FavoriteDAO;
import com.mrp.dao.UserDAO;
import com.mrp.model.User;
import com.mrp.util.Passwords;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Service layer: user registration, profile, favorites, and leaderboard.
 */
public class UserService {
    public static class BadRequest extends Exception { public BadRequest(String m){super(m);} }

    public void register(User u) throws Exception {
        if (u == null || u.username == null || u.username.isBlank() || u.password == null || u.password.length()<3) {
            throw new BadRequest("invalid username/password");
        }
        String hash = Passwords.hash(u.password);
        try {
            UserDAO.insert(u.username, hash);
        } catch (SQLException e) {
            String msg = (e.getMessage() == null ? "" : e.getMessage().toLowerCase());
            if (msg.contains("duplicate") || msg.contains("unique"))
                throw new BadRequest("username exists");
            throw e;
        }
    }

    public Map<String,Object> profile(String username) throws Exception {
        User p = UserDAO.profile(username);
        if (p == null) throw new BadRequest("no such user");
        return Map.of(
                "username", p.username,
                "totalRatings", p.totalRatings,
                "averageScore", p.averageScore,
                "favoriteGenre", p.favoriteGenre
        );
    }

    public List<Map<String,Object>> favorites(String username) throws Exception {
        var u = UserDAO.findByUsername(username).orElseThrow(() -> new BadRequest("no such user"));
        return FavoriteDAO.list(u.id);
    }

    public void addFavorite(String username, int mediaId) throws Exception {
        var u = UserDAO.findByUsername(username).orElseThrow(() -> new BadRequest("no such user"));
        FavoriteDAO.add(u.id, mediaId);
    }

    public void removeFavorite(String username, int mediaId) throws Exception {
        var u = UserDAO.findByUsername(username).orElseThrow(() -> new BadRequest("no such user"));
        FavoriteDAO.remove(u.id, mediaId);
    }

    public List<Map<String,Object>> leaderboard() throws Exception {
        return UserDAO.leaderboard();
    }
}
