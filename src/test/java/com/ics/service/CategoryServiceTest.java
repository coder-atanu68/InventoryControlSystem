package com.ics.service;

import com.ics.model.Category;
import com.ics.model.Product;
import com.ics.repository.CategoryRepository;
import com.ics.repository.ProductRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryServiceTest {
    @Test
    void createRejectsBlankOrDuplicateNameAndTrimsFields() {
        CategoryRepository categories = mock(CategoryRepository.class);
        ProductRepository products = mock(ProductRepository.class);
        SequenceService sequence = mock(SequenceService.class);
        CategoryService service = new CategoryService(categories, products, sequence);

        assertThrows(IllegalArgumentException.class, () -> service.create(new Category(0, "   ", "Desc")));

        when(categories.findByNameIgnoreCase("Stationery")).thenReturn(Optional.empty());
        when(sequence.nextId("categories")).thenReturn(1);
        Category category = new Category(0, " Stationery ", "  Office supplies  ");
        when(categories.save(category)).thenReturn(category);

        Category created = service.create(category);
        assertEquals(1, created.getId());
        assertEquals("Stationery", created.getName());
        assertEquals("Office supplies", created.getDescription());

        when(categories.findByNameIgnoreCase("Stationery")).thenReturn(Optional.of(created));
        assertThrows(IllegalArgumentException.class,
                () -> service.create(new Category(0, "Stationery", "Duplicate")));
    }

    @Test
    void updateRejectsDuplicateNameAndUpdatesDescription() {
        CategoryRepository categories = mock(CategoryRepository.class);
        ProductRepository products = mock(ProductRepository.class);
        SequenceService sequence = mock(SequenceService.class);
        CategoryService service = new CategoryService(categories, products, sequence);

        Category existing = new Category(1, "Stationery", "Old");
        Category other = new Category(2, "Electronics", "Gadgets");
        when(categories.findById(1)).thenReturn(Optional.of(existing));
        when(categories.findByNameIgnoreCase("Electronics")).thenReturn(Optional.of(other));

        assertThrows(IllegalArgumentException.class,
                () -> service.update(1, new Category(0, "Electronics", "New")));

        when(categories.findByNameIgnoreCase("Stationery")).thenReturn(Optional.of(existing));
        when(categories.save(existing)).thenReturn(existing);
        Category updated = service.update(1, new Category(0, " Stationery ", "   "));
        assertEquals("Stationery", updated.getName());
        assertNull(updated.getDescription());
    }

    @Test
    void deleteRejectsCategoryInUseAndDeletesUnusedCategory() {
        CategoryRepository categories = mock(CategoryRepository.class);
        ProductRepository products = mock(ProductRepository.class);
        SequenceService sequence = mock(SequenceService.class);
        CategoryService service = new CategoryService(categories, products, sequence);

        Category existing = new Category(1, "Stationery", null);
        when(categories.findById(1)).thenReturn(Optional.of(existing));
        when(products.findByCategoryId(1)).thenReturn(List.of(new Product()));

        assertThrows(IllegalArgumentException.class, () -> service.delete(1));
        verify(categories, never()).delete(any());

        when(products.findByCategoryId(1)).thenReturn(List.of());
        service.delete(1);
        verify(categories).delete(existing);
    }
}
