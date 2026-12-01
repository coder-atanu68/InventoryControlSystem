package com.ics.dao;

import com.ics.model.Product;
import com.ics.repository.CategoryRepository;
import com.ics.repository.ProductRepository;
import com.ics.repository.StockTransactionRepository;
import com.ics.repository.SupplierRepository;
import com.ics.service.SequenceService;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * MongoDB-backed data access object for Product.
 * The ProductService -> ProductDao dependency is retained from the original UML.
 */
@Repository
public class ProductDao {
    private final ProductRepository products;
    private final StockTransactionRepository transactions;
    private final CategoryRepository categories;
    private final SupplierRepository suppliers;
    private final SequenceService sequence;

    public ProductDao(ProductRepository products,
                      StockTransactionRepository transactions,
                      CategoryRepository categories,
                      SupplierRepository suppliers,
                      SequenceService sequence) {
        this.products = products;
        this.transactions = transactions;
        this.categories = categories;
        this.suppliers = suppliers;
        this.sequence = sequence;
    }

    public int nextId() {
        return sequence.nextId("products");
    }

    public Optional<Product> findById(int id) {
        return products.findById(id);
    }

    public Optional<Product> findBySkuIgnoreCase(String sku) {
        return products.findBySkuIgnoreCase(sku);
    }

    public boolean categoryExists(int categoryId) {
        return categories.existsById(categoryId);
    }

    public boolean supplierExists(int supplierId) {
        return suppliers.existsById(supplierId);
    }

    public Product save(Product product) {
        return products.save(product);
    }

    @Transactional
    public void delete(int id) {
        Product existing = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found."));
        transactions.deleteByProductId(id);
        products.delete(existing);
    }

    public List<Product> findAll() {
        return products.findAllByOrderByNameAsc();
    }

    public List<Product> search(String query) {
        if (query == null || query.isBlank()) return findAll();
        String term = query.trim();
        return products.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCaseOrderByNameAsc(term, term);
    }
}
