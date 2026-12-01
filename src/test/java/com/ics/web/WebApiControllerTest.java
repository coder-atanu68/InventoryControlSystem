package com.ics.web;

import com.ics.model.Category;
import com.ics.model.Product;
import com.ics.model.StockTransaction;
import com.ics.model.Supplier;
import com.ics.service.CategoryService;
import com.ics.service.ProductService;
import com.ics.service.StockService;
import com.ics.service.SupplierService;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        ProductController.class,
        CategoryController.class,
        SupplierController.class,
        StockController.class,
        InventoryController.class,
        ReportController.class,
        HealthController.class,
        ApiExceptionHandler.class
})
class WebApiControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;
    @MockitoBean
    private CategoryService categoryService;
    @MockitoBean
    private SupplierService supplierService;
    @MockitoBean
    private StockService stockService;
    @MockitoBean
    private MongoTemplate mongoTemplate;

    @Test
    void healthReturnsUpWhenMongoPingSucceedsAndDownWhenItFails() throws Exception {
        when(mongoTemplate.executeCommand("{ ping: 1 }")).thenReturn(new Document("ok", 1));
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("connected"));

        when(mongoTemplate.executeCommand("{ ping: 1 }")).thenThrow(new RuntimeException("Timed out"));
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("DOWN"))
                .andExpect(jsonPath("$.database").value("disconnected"));
    }

    @Test
    void productEndpointsHandleCrudAndDuplicateConflict() throws Exception {
        Product saved = new Product(1, "SKU-1", "Notebook", 1, 2, 45.0, 10, 3);
        when(productService.create(any(Product.class))).thenReturn(saved);
        when(productService.search(null)).thenReturn(List.of(saved));
        when(productService.get(1)).thenReturn(saved);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"SKU-1\",\"name\":\"Notebook\",\"categoryId\":1,\"supplierId\":2,\"unitPrice\":45.0,\"quantity\":10,\"minimumStock\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sku").value("SKU-1"));

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Notebook"));

        when(productService.create(any(Product.class))).thenThrow(new DuplicateKeyException("dup"));
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"SKU-1\",\"name\":\"Notebook\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());
        verify(productService).delete(1);
    }

    @Test
    void categoryAndSupplierEndpointsWork() throws Exception {
        Category category = new Category(1, "Stationery", "Office items");
        when(categoryService.findAll()).thenReturn(List.of(category));
        when(categoryService.create(any(Category.class))).thenReturn(category);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Stationery\",\"description\":\"Office items\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Stationery"));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        Supplier supplier = new Supplier(1, "Acme", "Jane", "999", "jane@acme.test", "Road 1");
        when(supplierService.findAll()).thenReturn(List.of(supplier));
        when(supplierService.create(any(Supplier.class))).thenReturn(supplier);

        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Acme\",\"contactPerson\":\"Jane\",\"phone\":\"999\",\"email\":\"jane@acme.test\",\"address\":\"Road 1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Acme"));
    }

    @Test
    void stockInventoryDashboardAndReportsEndpointsWork() throws Exception {
        StockTransaction tx = new StockTransaction(1, 1, StockTransaction.TransactionType.IN, 5,
                LocalDateTime.of(2026, 12, 1, 10, 30), "Restock");
        when(stockService.record(eq(1), eq(StockTransaction.TransactionType.IN), eq(5), eq("Restock"), any()))
                .thenReturn(tx);
        when(stockService.record(eq(1), eq(StockTransaction.TransactionType.OUT), eq(50), eq(""), any()))
                .thenThrow(new IllegalArgumentException("Insufficient stock. Available quantity: 5"));
        when(stockService.history()).thenReturn(List.of(tx));

        mockMvc.perform(post("/api/stock/in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"quantity\":5,\"transactionDate\":\"2026-12-01T10:30\",\"notes\":\"Restock\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("IN"));

        mockMvc.perform(post("/api/stock/out")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"quantity\":0,\"notes\":\"Invalid\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantity must be greater than zero."));

        mockMvc.perform(post("/api/stock/out")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"quantity\":50,\"notes\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient stock. Available quantity: 5"));

        Product lowProduct = new Product(1, "SKU-1", "Notebook", 1, 1, 20.0, 2, 5);
        when(productService.findAll()).thenReturn(List.of(lowProduct));
        when(productService.findLowStock()).thenReturn(List.of(lowProduct));
        when(productService.search("SKU")).thenReturn(List.of(lowProduct));

        mockMvc.perform(get("/api/inventory").param("search", "SKU"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("SKU-1"));

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productCount").value(1))
                .andExpect(jsonPath("$.availableUnits").value(2))
                .andExpect(jsonPath("$.lowStockCount").value(1));

        mockMvc.perform(get("/api/reports/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inventoryValue").value(40.0))
                .andExpect(jsonPath("$.stockInQuantity").value(5))
                .andExpect(jsonPath("$.stockInTransactions").value(1));
    }
}
