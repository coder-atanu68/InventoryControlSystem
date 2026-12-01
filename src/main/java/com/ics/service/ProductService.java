package com.ics.service;

import com.ics.dao.ProductDao;
import com.ics.model.Product;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductDao productDao;

    public ProductService(ProductDao productDao) {
        this.productDao = productDao;
    }

    public Product create(Product product) {
        validate(product, true);
        validateReferences(product);
        String sku = product.getSku().trim();
        productDao.findBySkuIgnoreCase(sku)
                .ifPresent(existing -> { throw new IllegalArgumentException("SKU already exists."); });

        product.setId(productDao.nextId());
        product.setSku(sku);
        product.setName(product.getName().trim());
        return productDao.save(product);
    }

    public Product update(int id, Product submitted) {
        validate(submitted, false);
        validateReferences(submitted);
        Product existing = get(id);
        String sku = submitted.getSku().trim();
        productDao.findBySkuIgnoreCase(sku)
                .filter(found -> found.getId() != id)
                .ifPresent(found -> { throw new IllegalArgumentException("SKU already exists."); });

        existing.setSku(sku);
        existing.setName(submitted.getName().trim());
        existing.setCategoryId(submitted.getCategoryId());
        existing.setSupplierId(submitted.getSupplierId());
        existing.setUnitPrice(submitted.getUnitPrice());
        existing.setMinimumStock(submitted.getMinimumStock());
        // Quantity is intentionally changed only through stock inward/outward,
        // so every stock adjustment is represented in transaction history.
        return productDao.save(existing);
    }

    public void delete(int id) {
        productDao.delete(id);
    }

    public Product get(int id) {
        return productDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found."));
    }

    public List<Product> findAll() {
        return productDao.findAll();
    }

    public List<Product> search(String query) {
        return productDao.search(query);
    }

    public List<Product> findLowStock() {
        return findAll().stream()
                .filter(product -> product.getQuantity() <= product.getMinimumStock())
                .toList();
    }

    private void validateReferences(Product product) {
        if (product.getCategoryId() != null && !productDao.categoryExists(product.getCategoryId())) {
            throw new IllegalArgumentException("Selected category does not exist.");
        }
        if (product.getSupplierId() != null && !productDao.supplierExists(product.getSupplierId())) {
            throw new IllegalArgumentException("Selected supplier does not exist.");
        }
    }

    private void validate(Product product, boolean creating) {
        if (product.getSku() == null || product.getSku().isBlank()) {
            throw new IllegalArgumentException("Product SKU is required.");
        }
        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (!Double.isFinite(product.getUnitPrice()) || product.getUnitPrice() < 0
                || product.getMinimumStock() < 0 || (creating && product.getQuantity() < 0)) {
            throw new IllegalArgumentException("Price and stock quantities cannot be negative or invalid.");
        }
    }
}
