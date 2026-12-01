package com.ics.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates the tables used by the Inventory Control System when they are missing. */
public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static void initialize() {
        try (Connection connection = DatabaseManager.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS categories (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL UNIQUE,
                        description TEXT
                    )
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS suppliers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        contact_person TEXT,
                        phone TEXT,
                        email TEXT,
                        address TEXT
                    )
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS products (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        sku TEXT NOT NULL UNIQUE,
                        name TEXT NOT NULL,
                        category_id INTEGER,
                        supplier_id INTEGER,
                        unit_price REAL NOT NULL DEFAULT 0 CHECK (unit_price >= 0),
                        quantity INTEGER NOT NULL DEFAULT 0 CHECK (quantity >= 0),
                        minimum_stock INTEGER NOT NULL DEFAULT 0 CHECK (minimum_stock >= 0),
                        FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
                        FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE SET NULL
                    )
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS stock_transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        product_id INTEGER NOT NULL,
                        transaction_type TEXT NOT NULL CHECK (transaction_type IN ('IN', 'OUT')),
                        quantity INTEGER NOT NULL CHECK (quantity > 0),
                        transaction_date TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        notes TEXT,
                        FOREIGN KEY (product_id) REFERENCES products(id)
                    )
                    """);
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not initialize the SQLite database.", exception);
        }
    }
}
