package com.ics.dao;

import com.ics.database.DatabaseManager;
import com.ics.model.Supplier;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierDao {
    public int create(Supplier supplier) throws SQLException {
        String sql = "INSERT INTO suppliers(name, contact_person, phone, email, address) VALUES(?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setValues(statement, supplier); statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) { if (keys.next()) return keys.getInt(1); }
        }
        throw new SQLException("Supplier could not be created.");
    }
    public void update(Supplier supplier) throws SQLException {
        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement statement = connection.prepareStatement("UPDATE suppliers SET name=?, contact_person=?, phone=?, email=?, address=? WHERE id=?")) {
            setValues(statement, supplier); statement.setInt(6, supplier.getId()); statement.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM suppliers WHERE id=?")) { statement.setInt(1, id); statement.executeUpdate(); }
    }
    public List<Supplier> findAll() throws SQLException {
        List<Supplier> suppliers = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection(); Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery("SELECT * FROM suppliers ORDER BY name")) {
            while (rs.next()) suppliers.add(map(rs));
        }
        return suppliers;
    }
    private void setValues(PreparedStatement statement, Supplier supplier) throws SQLException {
        statement.setString(1, supplier.getName()); statement.setString(2, supplier.getContactPerson()); statement.setString(3, supplier.getPhone()); statement.setString(4, supplier.getEmail()); statement.setString(5, supplier.getAddress());
    }
    private Supplier map(ResultSet rs) throws SQLException { return new Supplier(rs.getInt("id"), rs.getString("name"), rs.getString("contact_person"), rs.getString("phone"), rs.getString("email"), rs.getString("address")); }
}
