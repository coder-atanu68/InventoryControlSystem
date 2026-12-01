package com.ics.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Provides SQLite database connections for the application. */
public final class DatabaseManager {
    private static final String DEFAULT_DATABASE_URL = "jdbc:sqlite:ics.db";

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        String databaseUrl = System.getProperty("ics.database.url", DEFAULT_DATABASE_URL);
        Connection connection = DriverManager.getConnection(databaseUrl);
        try (var statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }
}
