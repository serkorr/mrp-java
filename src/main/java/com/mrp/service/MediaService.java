package com.mrp.service;

import com.mrp.dao.MediaDAO;
import com.mrp.dao.UserDAO;
import com.mrp.model.Media;

import java.util.List;
import java.util.Map;

/**
 * Service layer: media CRUD, search/filter/sort; enforces creator-only edit/delete.
 */
public class MediaService {
    public static class BadRequest extends Exception { public BadRequest(String m){super(m);} }
    public static class Forbidden extends Exception { public Forbidden(String m){super(m);} }

    public int create(String username, Media m) throws Exception {
        if (m == null || m.title == null || m.title.isBlank() || m.mediaType == null) throw new BadRequest("invalid media");
        var u = UserDAO.findByUsername(username).orElseThrow(() -> new BadRequest("no such user"));
        return MediaDAO.insert(u.id, m);
    }

    public Media get(int id) throws Exception {
        Media m = MediaDAO.get(id);
        if (m == null) throw new BadRequest("not found");
        return m;
    }

    public void update(String username, int id, Media m) throws Exception {
        var u = UserDAO.findByUsername(username).orElseThrow(() -> new BadRequest("no such user"));
        if (!MediaDAO.isCreator(id, u.id)) throw new Forbidden("only creator can edit");
        MediaDAO.update(id, m);
    }

    public void delete(String username, int id) throws Exception {
        var u = UserDAO.findByUsername(username).orElseThrow(() -> new BadRequest("no such user"));
        if (!MediaDAO.isCreator(id, u.id)) throw new Forbidden("only creator can delete");
        MediaDAO.delete(id);
    }

    public List<Media> search(Map<String,String> q) throws Exception {
        String title = q.get("title");
        String type = q.get("type");
        String genre = q.get("genre");
        Integer year = q.containsKey("year") ? Integer.valueOf(q.get("year")) : null;
        Integer ageMin = q.containsKey("ageMin") ? Integer.valueOf(q.get("ageMin")) : null;
        Integer ageMax = q.containsKey("ageMax") ? Integer.valueOf(q.get("ageMax")) : null;
        Double minScore = q.containsKey("minScore") ? Double.valueOf(q.get("minScore")) : null;
        String sort = q.getOrDefault("sort","id");
        return MediaDAO.search(title, type, genre, year, ageMin, ageMax, minScore, sort);
    }
}
