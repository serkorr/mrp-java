package com.mrp.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
    private static final String URL = Config.get("db.url", "jdbc:postgresql://localhost:5432/mrp");
    private static final String USER = Config.get("db.user", "mrp");
    private static final String PASS = Config.get("db.pass", "mrp");

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}