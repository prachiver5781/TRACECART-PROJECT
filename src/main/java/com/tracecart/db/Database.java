package com.tracecart.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a connection to the TraceCart MySQL database. */
public class Database {
    private static final String URL = System.getenv().getOrDefault(
            "TRACECART_DB_URL",
            "jdbc:mysql://localhost:3306/tracecart?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = System.getenv().getOrDefault("TRACECART_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("TRACECART_DB_PASSWORD", "");

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
