package com.ics.service;

import com.ics.model.Category;
import com.ics.repository.CategoryRepository;
import com.ics.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final SequenceService sequence;

    public CategoryService(CategoryRepository categories, ProductRepository products, SequenceService sequence) {
        this.categories = categories;
        this.products = products;
        this.sequence = sequence;
    }

    public Category create(Category category) {
        validate(category);
        String name = category.getName().trim();
        categories.findByNameIgnoreCase(name)
                .ifPresent(existing -> { throw new IllegalArgumentException("Category name already exists."); });
        category.setId(sequence.nextId("categories"));
        category.setName(name);
        category.setDescription(clean(category.getDescription()));
        return categories.save(category);
    }

    public Category update(int id, Category submitted) {
        validate(submitted);
        String name = submitted.getName().trim();
        Category existing = get(id);
        categories.findByNameIgnoreCase(name)
                .filter(found -> found.getId() != id)
                .ifPresent(found -> { throw new IllegalArgumentException("Category name already exists."); });
        existing.setName(name);
        existing.setDescription(clean(submitted.getDescription()));
        return categories.save(existing);
    }

    @Transactional
    public void delete(int id) {
        Category category = get(id);
        if (!products.findByCategoryId(id).isEmpty()) {
            throw new IllegalArgumentException("This category is assigned to products. Reassign those products before deleting it.");
        }
        categories.delete(category);
    }

    public Category get(int id) {
        return categories.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found."));
    }

    public List<Category> findAll() {
        return categories.findAllByOrderByNameAsc();
    }

    private void validate(Category category) {
        if (category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException("Category name is required.");
        }
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
