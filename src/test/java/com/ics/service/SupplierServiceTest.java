package com.ics.service;

import com.ics.model.Product;
import com.ics.model.Supplier;
import com.ics.repository.ProductRepository;
import com.ics.repository.SupplierRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SupplierServiceTest {
    @Test
    void createRejectsDuplicateNameAndInvalidEmail() {
        SupplierRepository suppliers = mock(SupplierRepository.class);
        ProductRepository products = mock(ProductRepository.class);
        SequenceService sequence = mock(SequenceService.class);
        SupplierService service = new SupplierService(suppliers, products, sequence);

        assertThrows(IllegalArgumentException.class,
                () -> service.create(new Supplier(0, "Apex", "Bob", "12345", "invalid-email", "Addr")));

        when(suppliers.findByNameIgnoreCase("Apex Traders")).thenReturn(Optional.empty());
        when(sequence.nextId("suppliers")).thenReturn(1);
        Supplier supplier = new Supplier(0, " Apex Traders ", " Bob ", " 99999 ", " bob@example.com ", " ");
        when(suppliers.save(supplier)).thenReturn(supplier);

        Supplier created = service.create(supplier);
        assertEquals(1, created.getId());
        assertEquals("Apex Traders", created.getName());
        assertEquals("Bob", created.getContactPerson());
        assertEquals("bob@example.com", created.getEmail());
        assertNull(created.getAddress());

        when(suppliers.findByNameIgnoreCase("Apex Traders")).thenReturn(Optional.of(created));
        assertThrows(IllegalArgumentException.class,
                () -> service.create(new Supplier(0, "Apex Traders", null, null, null, null)));
    }

    @Test
    void deleteUnassignsProductsBeforeDeletingSupplier() {
        SupplierRepository suppliers = mock(SupplierRepository.class);
        ProductRepository products = mock(ProductRepository.class);
        SequenceService sequence = mock(SequenceService.class);
        SupplierService service = new SupplierService(suppliers, products, sequence);

        Supplier supplier = new Supplier(5, "Apex", null, null, null, null);
        Product product = new Product(10, "PEN-001", "Pen", null, 5, 10.0, 4, 2);
        when(suppliers.findById(5)).thenReturn(Optional.of(supplier));
        when(products.findBySupplierId(5)).thenReturn(List.of(product));

        service.delete(5);

        assertNull(product.getSupplierId());
        verify(products).save(product);
        verify(suppliers).delete(supplier);
    }
}
