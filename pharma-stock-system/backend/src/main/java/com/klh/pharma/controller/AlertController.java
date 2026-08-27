package com.klh.pharma.controller;

import com.klh.pharma.entity.Batch;
import com.klh.pharma.service.BatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final BatchService batchService;

    @GetMapping("/expired")
    public List<Batch> expired() {
        return batchService.findExpired();
    }

    @GetMapping("/expiring-soon")
    public List<Batch> expiringSoon(@RequestParam(defaultValue = "30") int days) {
        return batchService.findExpiringWithin(days);
    }
}
