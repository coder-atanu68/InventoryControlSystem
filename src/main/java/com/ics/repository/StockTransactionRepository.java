package com.ics.repository;
import com.ics.model.StockTransaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface StockTransactionRepository extends MongoRepository<StockTransaction, Integer> { List<StockTransaction> findAllByOrderByTransactionDateDescIdDesc(); void deleteByProductId(int productId); }
