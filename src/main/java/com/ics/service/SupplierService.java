package com.ics.service;

import com.ics.model.Supplier;
import com.ics.repository.ProductRepository;
import com.ics.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierService {
    private final SupplierRepository suppliers;
    private final ProductRepository products;
    private final SequenceService sequence;

    public SupplierService(SupplierRepository suppliers, ProductRepository products, SequenceService sequence) {
        this.suppliers = suppliers;
        this.products = products;
        this.sequence = sequence;
    }

    public Supplier create(Supplier supplier) {
        validate(supplier);
        String name = supplier.getName().trim();
        suppliers.findByNameIgnoreCase(name)
                .ifPresent(existing -> { throw new IllegalArgumentException("Supplier name already exists."); });
        supplier.setId(sequence.nextId("suppliers"));
        supplier.setName(name);
        supplier.setContactPerson(clean(supplier.getContactPerson()));
        supplier.setPhone(clean(supplier.getPhone()));
        supplier.setEmail(clean(supplier.getEmail()));
        supplier.setAddress(clean(supplier.getAddress()));
        return suppliers.save(supplier);
    }

    public Supplier update(int id, Supplier submitted) {
        validate(submitted);
        String name = submitted.getName().trim();
        Supplier existing = get(id);
        suppliers.findByNameIgnoreCase(name)
                .filter(found -> found.getId() != id)
                .ifPresent(found -> { throw new IllegalArgumentException("Supplier name already exists."); });
        existing.setName(name);
        existing.setContactPerson(clean(submitted.getContactPerson()));
        existing.setPhone(clean(submitted.getPhone()));
        existing.setEmail(clean(submitted.getEmail()));
        existing.setAddress(clean(submitted.getAddress()));
        return suppliers.save(existing);
    }

    @Transactional
    public void delete(int id) {
        Supplier supplier = get(id);
        products.findBySupplierId(id).forEach(product -> {
            product.setSupplierId(null);
            products.save(product);
        });
        suppliers.delete(supplier);
    }

    public Supplier get(int id) {
        return suppliers.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found."));
    }

    public List<Supplier> findAll() {
        return suppliers.findAllByOrderByNameAsc();
    }

    private void validate(Supplier supplier) {
        if (supplier.getName() == null || supplier.getName().isBlank()) {
            throw new IllegalArgumentException("Supplier name is required.");
        }
        if (supplier.getEmail() != null && !supplier.getEmail().isBlank()
                && !supplier.getEmail().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Enter a valid supplier email address.");
        }
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
