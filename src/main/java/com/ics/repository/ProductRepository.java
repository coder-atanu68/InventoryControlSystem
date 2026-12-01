package com.ics.repository;
import com.ics.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;
public interface ProductRepository extends MongoRepository<Product, Integer> {
 List<Product> findAllByOrderByNameAsc(); Optional<Product> findBySkuIgnoreCase(String sku);
 List<Product> findByNameContainingIgnoreCaseOrSkuContainingIgnoreCaseOrderByNameAsc(String name, String sku);
 List<Product> findByCategoryId(Integer categoryId); List<Product> findBySupplierId(Integer supplierId);
}
