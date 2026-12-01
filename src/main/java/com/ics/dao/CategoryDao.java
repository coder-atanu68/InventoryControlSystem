package com.ics.dao;

import com.ics.database.DatabaseManager;
import com.ics.model.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDao {
    public int create(Category category) throws SQLException {
        String sql = "INSERT INTO categories(name, description) VALUES(?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, category.getName());
            statement.setString(2, category.getDescription());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Category could not be created.");
    }

    public void update(Category category) throws SQLException {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE categories SET name = ?, description = ? WHERE id = ?")) {
            statement.setString(1, category.getName()); statement.setString(2, category.getDescription()); statement.setInt(3, category.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM categories WHERE id = ?")) {
            statement.setInt(1, id); statement.executeUpdate();
        }
    }

    public List<Category> findAll() throws SQLException {
        List<Category> categories = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection(); Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT id, name, description FROM categories ORDER BY name")) {
            while (resultSet.next()) categories.add(new Category(resultSet.getInt("id"), resultSet.getString("name"), resultSet.getString("description")));
        }
        return categories;
    }
}
