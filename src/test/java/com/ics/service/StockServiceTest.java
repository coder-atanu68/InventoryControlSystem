package com.ics.service;

import com.ics.model.Product;
import com.ics.model.StockTransaction.TransactionType;
import com.ics.repository.ProductRepository;
import com.ics.repository.StockTransactionRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StockServiceTest {
    @Test
    void inwardAndOutwardUpdateStockAndRejectInsufficientQuantity() {
        ProductRepository products = mock(ProductRepository.class);
        StockTransactionRepository transactions = mock(StockTransactionRepository.class);
        SequenceService sequence = mock(SequenceService.class);
        Product product = new Product(1, "PEN-001", "Pen", null, null, 10, 5, 2);
        when(products.findById(1)).thenReturn(Optional.of(product));
        when(sequence.nextId("stockTransactions")).thenReturn(1, 2);

        StockService service = new StockService(products, transactions, sequence);
        service.record(1, TransactionType.IN, 3, "Delivery");
        assertEquals(8, product.getQuantity());
        service.record(1, TransactionType.OUT, 6, "Sale");
        assertEquals(2, product.getQuantity());
        assertThrows(IllegalArgumentException.class, () -> service.record(1, TransactionType.OUT, 3, "Too many"));
        verify(products, times(2)).save(product);
        verify(transactions, times(2)).save(any());
    }

    @Test
    void rejectsStockOverflow() {
        ProductRepository products = mock(ProductRepository.class);
        Product product = new Product(1, "PEN-001", "Pen", null, null, 10, Integer.MAX_VALUE, 2);
        when(products.findById(1)).thenReturn(Optional.of(product));
        StockService service = new StockService(products, mock(StockTransactionRepository.class), mock(SequenceService.class));
        assertThrows(IllegalArgumentException.class, () -> service.record(1, TransactionType.IN, 1, "Overflow"));
        verify(products, never()).save(any());
    }
}
