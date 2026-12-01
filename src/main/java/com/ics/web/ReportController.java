package com.ics.web;

import com.ics.model.Product;
import com.ics.model.StockTransaction;
import com.ics.service.ProductService;
import com.ics.service.StockService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ProductService products;
    private final StockService stock;

    public ReportController(ProductService products, StockService stock) {
        this.products = products;
        this.stock = stock;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        List<Product> allProducts = products.findAll();
        List<StockTransaction> transactions = stock.history();

        int stockInQuantity = transactions.stream()
                .filter(t -> t.getTransactionType() == StockTransaction.TransactionType.IN)
                .mapToInt(StockTransaction::getQuantity).sum();
        int stockOutQuantity = transactions.stream()
                .filter(t -> t.getTransactionType() == StockTransaction.TransactionType.OUT)
                .mapToInt(StockTransaction::getQuantity).sum();
        double inventoryValue = allProducts.stream()
                .mapToDouble(p -> p.getUnitPrice() * p.getQuantity()).sum();
        long lowStockCount = allProducts.stream()
                .filter(p -> p.getQuantity() <= p.getMinimumStock()).count();

        return Map.of(
                "productCount", allProducts.size(),
                "availableUnits", allProducts.stream().mapToInt(Product::getQuantity).sum(),
                "lowStockCount", lowStockCount,
                "inventoryValue", inventoryValue,
                "stockInTransactions", transactions.stream().filter(t -> t.getTransactionType() == StockTransaction.TransactionType.IN).count(),
                "stockOutTransactions", transactions.stream().filter(t -> t.getTransactionType() == StockTransaction.TransactionType.OUT).count(),
                "stockInQuantity", stockInQuantity,
                "stockOutQuantity", stockOutQuantity
        );
    }
}
