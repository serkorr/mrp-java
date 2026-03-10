package com.mrp.util;

import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Properties props = new Properties();
    static {
        try (InputStream is = Config.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (is != null) props.load(is);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load application.properties", e);
        }
    }
    public static String get(String key, String def) {
        String envKey = key.replace('.', '_').toUpperCase();
        String val = System.getenv(envKey);
        if (val == null || val.isEmpty()) val = System.getenv("MRP_" + envKey);
        if (val != null && !val.isEmpty()) return val;
        val = props.getProperty(key);
        return val != null ? val : def;
    }
}