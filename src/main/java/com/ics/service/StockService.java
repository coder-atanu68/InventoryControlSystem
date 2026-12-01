package com.ics.service;

import com.ics.model.Product;
import com.ics.model.StockTransaction;
import com.ics.model.StockTransaction.TransactionType;
import com.ics.repository.ProductRepository;
import com.ics.repository.StockTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StockService {
    private final ProductRepository products;
    private final StockTransactionRepository transactions;
    private final SequenceService sequence;

    public StockService(ProductRepository products, StockTransactionRepository transactions, SequenceService sequence) {
        this.products = products;
        this.transactions = transactions;
        this.sequence = sequence;
    }

    @Transactional
    public StockTransaction record(int productId, TransactionType type, int quantity, String notes) {
        return record(productId, type, quantity, notes, null);
    }

    @Transactional
    public StockTransaction record(int productId, TransactionType type, int quantity, String notes, LocalDateTime transactionDate) {
        if (productId <= 0) throw new IllegalArgumentException("Select a product.");
        if (type == null) throw new IllegalArgumentException("Select a stock transaction type.");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");

        Product product = products.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found."));

        if (type == TransactionType.OUT && product.getQuantity() < quantity) {
            throw new IllegalArgumentException("Insufficient stock. Available quantity: " + product.getQuantity());
        }
        if (type == TransactionType.IN && product.getQuantity() > Integer.MAX_VALUE - quantity) {
            throw new IllegalArgumentException("The resulting stock quantity is too large.");
        }

        int updatedQuantity = type == TransactionType.IN
                ? product.getQuantity() + quantity
                : product.getQuantity() - quantity;
        product.setQuantity(updatedQuantity);
        products.save(product);

        StockTransaction transaction = new StockTransaction(
                sequence.nextId("stockTransactions"), productId, type, quantity,
                transactionDate == null ? LocalDateTime.now() : transactionDate,
                notes == null ? "" : notes.trim());
        return transactions.save(transaction);
    }

    public List<StockTransaction> history() {
        return transactions.findAllByOrderByTransactionDateDescIdDesc();
    }
}
