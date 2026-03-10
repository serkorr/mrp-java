package com.mrp.http.handlers;

import com.mrp.util.JSON;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Shared HTTP response helpers. */
class Responses {
    static void json(HttpExchange ex, int code, Object body) {
        try {
            byte[] data = JSON.MAPPER.writeValueAsBytes(body);
            ex.getResponseHeaders().set("Content-Type", "application/json");
            ex.sendResponseHeaders(code, data.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(data); }
        } catch (IOException e) {
            try { ex.sendResponseHeaders(500, -1); } catch (IOException ignored) {}
        }
    }

    static void error(HttpExchange ex) { json(ex, 500, Map.of("error","internal")); }
}

/** Query string parsing for handlers. */
class Queries {
    static Map<String, String> parse(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String p : raw.split("&")) {
            String[] kv = p.split("=",2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length>1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(k, v);
        }
        return map;
    }
}