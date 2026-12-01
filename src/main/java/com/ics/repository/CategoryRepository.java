package com.ics.repository;
import com.ics.model.Category;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;
public interface CategoryRepository extends MongoRepository<Category, Integer> { List<Category> findAllByOrderByNameAsc(); Optional<Category> findByNameIgnoreCase(String name); }
