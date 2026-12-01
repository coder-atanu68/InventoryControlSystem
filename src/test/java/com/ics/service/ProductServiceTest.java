package com.ics.service;

import com.ics.dao.ProductDao;
import com.ics.model.Product;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {
    @Test
    void createRejectsDuplicateSkuAndAcceptsNewProduct() {
        ProductDao dao = mock(ProductDao.class);
        when(dao.nextId()).thenReturn(1);
        when(dao.findBySkuIgnoreCase("PEN-001")).thenReturn(Optional.empty());
        ProductService service = new ProductService(dao);

        Product product = new Product(0, "PEN-001", "Pen", null, null, 5, 1, 1);
        when(dao.save(product)).thenReturn(product);
        service.create(product);
        assertEquals(1, product.getId());
        verify(dao).save(product);

        when(dao.findBySkuIgnoreCase("PEN-001")).thenReturn(Optional.of(product));
        assertThrows(IllegalArgumentException.class,
                () -> service.create(new Product(0, "PEN-001", "Another", null, null, 5, 0, 0)));
    }

    @Test
    void createRejectsUnknownCategory() {
        ProductDao dao = mock(ProductDao.class);
        ProductService service = new ProductService(dao);
        Product product = new Product(0, "PEN-002", "Pen", 99, null, 5, 1, 1);
        when(dao.categoryExists(99)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.create(product));
        verify(dao, never()).save(any());
    }

    @Test
    void createRejectsNegativeValuesAndUnknownSupplier() {
        ProductDao dao = mock(ProductDao.class);
        ProductService service = new ProductService(dao);

        assertThrows(IllegalArgumentException.class,
                () -> service.create(new Product(0, "PEN-003", "Pen", null, null, -1, 0, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> service.create(new Product(0, "PEN-003", "Pen", null, null, 5, -1, 0)));

        when(dao.supplierExists(77)).thenReturn(false);
        assertThrows(IllegalArgumentException.class,
                () -> service.create(new Product(0, "PEN-003", "Pen", null, 77, 5, 1, 1)));
    }

    @Test
    void updatePreservesQuantityAndFindsLowStock() {
        ProductDao dao = mock(ProductDao.class);
        ProductService service = new ProductService(dao);
        Product existing = new Product(1, "PEN-001", "Pen", null, null, 10.0, 25, 5);
        when(dao.findById(1)).thenReturn(Optional.of(existing));
        when(dao.findBySkuIgnoreCase("PEN-001")).thenReturn(Optional.of(existing));
        when(dao.save(existing)).thenReturn(existing);

        Product submitted = new Product(1, " PEN-001 ", " Blue Pen ", null, null, 12.5, 999, 10);
        Product updated = service.update(1, submitted);

        assertEquals("PEN-001", updated.getSku());
        assertEquals("Blue Pen", updated.getName());
        assertEquals(12.5, updated.getUnitPrice());
        assertEquals(25, updated.getQuantity());
        assertEquals(10, updated.getMinimumStock());

        Product low = new Product(2, "P-2", "Low", null, null, 5, 3, 3);
        Product ok = new Product(3, "P-3", "Ok", null, null, 5, 4, 3);
        when(dao.findAll()).thenReturn(List.of(low, ok));
        assertEquals(List.of(low), service.findLowStock());
    }
}
