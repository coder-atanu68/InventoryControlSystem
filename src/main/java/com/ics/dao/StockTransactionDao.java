package com.ics.dao;

import com.ics.database.DatabaseManager;
import com.ics.model.StockTransaction;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StockTransactionDao {
    public List<StockTransaction> findAll() throws SQLException {
        List<StockTransaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM stock_transactions ORDER BY transaction_date DESC, id DESC";
        try (Connection connection = DatabaseManager.getConnection(); Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) transactions.add(map(rs));
        }
        return transactions;
    }

    private StockTransaction map(ResultSet rs) throws SQLException {
        return new StockTransaction(rs.getInt("id"), rs.getInt("product_id"),
                StockTransaction.TransactionType.valueOf(rs.getString("transaction_type")),
                rs.getInt("quantity"), LocalDateTime.parse(rs.getString("transaction_date").replace(' ', 'T')), rs.getString("notes"));
    }
}
