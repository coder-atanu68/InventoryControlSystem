package com.ics.repository;

import com.ics.model.Supplier;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends MongoRepository<Supplier, Integer> {
    List<Supplier> findAllByOrderByNameAsc();
    Optional<Supplier> findByNameIgnoreCase(String name);
}
