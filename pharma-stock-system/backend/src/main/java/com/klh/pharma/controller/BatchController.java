package com.klh.pharma.controller;

import com.klh.pharma.dto.BatchCreateRequest;
import com.klh.pharma.entity.Batch;
import com.klh.pharma.service.BatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    @PostMapping
    public Batch register(@Valid @RequestBody BatchCreateRequest request, Authentication auth) {
        return batchService.registerBatch(request, auth.getName());
    }

    @GetMapping
    public List<Batch> findAll() {
        return batchService.findAll();
    }

    @GetMapping("/{id}")
    public Batch findById(@PathVariable Long id) {
        return batchService.findById(id);
    }

    @GetMapping("/medicine/{medicineId}")
    public List<Batch> findByMedicine(@PathVariable Long medicineId) {
        return batchService.findByMedicine(medicineId);
    }

    @GetMapping("/expired")
    public List<Batch> expired() {
        return batchService.findExpired();
    }

    @GetMapping("/expiring")
    public List<Batch> expiringSoon(@RequestParam(defaultValue = "30") int days) {
        return batchService.findExpiringWithin(days);
    }
}
