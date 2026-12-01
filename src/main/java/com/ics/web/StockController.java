package com.ics.web;

import com.ics.model.StockTransaction;
import com.ics.model.StockTransaction.TransactionType;
import com.ics.service.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
public class StockController {
    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    @PostMapping("/in")
    @ResponseStatus(HttpStatus.CREATED)
    public StockTransaction inward(@Valid @RequestBody StockRequest request) {
        return service.record(request.productId(), TransactionType.IN, request.quantity(), request.notes(), request.transactionDate());
    }

    @PostMapping("/out")
    @ResponseStatus(HttpStatus.CREATED)
    public StockTransaction outward(@Valid @RequestBody StockRequest request) {
        return service.record(request.productId(), TransactionType.OUT, request.quantity(), request.notes(), request.transactionDate());
    }

    @GetMapping("/transactions")
    public List<StockTransaction> history() {
        return service.history();
    }
}
