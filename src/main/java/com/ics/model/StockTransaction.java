package com.ics.model;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("stockTransactions")
@CompoundIndex(name = "transactionDate_id_desc_idx", def = "{'transactionDate': -1, '_id': -1}")
public class StockTransaction {
    @Id
    private int id;
    @Indexed
    private int productId;
    private TransactionType transactionType;
    private int quantity;
    private LocalDateTime transactionDate;
    private String notes;

    public enum TransactionType { IN, OUT }

    public StockTransaction() {
    }

    public StockTransaction(int id, int productId, TransactionType transactionType,
                            int quantity, LocalDateTime transactionDate, String notes) {
        this.id = id;
        this.productId = productId;
        this.transactionType = transactionType;
        this.quantity = quantity;
        this.transactionDate = transactionDate;
        this.notes = notes;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
