package com.klh.pharma.controller;

import com.klh.pharma.dto.StockMovementRequest;
import com.klh.pharma.entity.StockTransaction;
import com.klh.pharma.service.StockTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockTransactionService stockTransactionService;

    @PostMapping("/movement")
    public StockTransaction recordMovement(@Valid @RequestBody StockMovementRequest request, Authentication auth) {
        return stockTransactionService.recordMovement(request, auth.getName());
    }

    @GetMapping
    public List<StockTransaction> findAll() {
        return stockTransactionService.findAll();
    }

    @GetMapping("/batch/{batchId}/history")
    public List<StockTransaction> historyForBatch(@PathVariable Long batchId) {
        return stockTransactionService.historyForBatch(batchId);
    }
}
