package com.mrp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.mrp.dao.MediaDAO;
import com.mrp.dao.RatingDAO;
import com.mrp.dao.UserDAO;
import com.mrp.model.Rating;

import java.util.List;

/**
 * Service layer: rating CRUD, moderation (confirmed), likes (1 per user per rating).
 */
public class RatingService {
    public static class BadRequest extends Exception { public BadRequest(String m){super(m);} }

    public int create(String username, int mediaId, JsonNode node) throws Exception {
        int stars = node.get("stars").asInt();
        String comment = node.has("comment") && !node.get("comment").isNull() ? node.get("comment").asText() : null;
        var u = UserDAO.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("no such user"));
        int id = RatingDAO.insert(mediaId, u.id, stars, comment);
        return id;
    }

    public void update(String username, int ratingId, JsonNode node) throws Exception {
        var u = UserDAO.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("no such user"));
        if (!RatingDAO.isOwner(ratingId, u.id)) throw new IllegalAccessException("not owner");
        Integer stars = node.has("stars") && !node.get("stars").isNull() ? node.get("stars").asInt() : null;
        String comment = node.has("comment") && !node.get("comment").isNull() ? node.get("comment").asText() : null;
        Boolean confirmed = node.has("confirmed") && !node.get("confirmed").isNull() ? node.get("confirmed").asBoolean() : null;
        RatingDAO.update(ratingId, stars, comment, confirmed);

        Rating r = RatingDAO.get(ratingId);
        if (r != null) MediaDAO.updateAverageScore(r.mediaId);
    }

    public void delete(String username, int ratingId) throws Exception {
        var u = UserDAO.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("no such user"));
        if (!RatingDAO.isOwner(ratingId, u.id)) throw new IllegalAccessException("not owner");
        Rating r = RatingDAO.get(ratingId);
        RatingDAO.delete(ratingId);
        if (r != null) MediaDAO.updateAverageScore(r.mediaId);
    }

    public void like(String username, int ratingId) throws BadRequest, Exception {
        var u = UserDAO.findByUsername(username).orElseThrow(() -> new BadRequest("no such user"));
        Rating r = RatingDAO.get(ratingId);
        if (r == null) throw new BadRequest("rating not found");
        if (r.userId == u.id) throw new BadRequest("cannot like own rating");
        if (!RatingDAO.like(u.id, ratingId)) throw new BadRequest("already liked");
    }

    public List<com.mrp.model.Rating> listForMedia(int mediaId, String viewerUsername) throws Exception {
        return RatingDAO.listForMedia(mediaId, viewerUsername);
    }
}
