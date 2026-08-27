package com.klh.pharma.controller;

import com.klh.pharma.entity.Warehouse;
import com.klh.pharma.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @PostMapping
    public Warehouse create(@RequestBody Warehouse warehouse, Authentication auth) {
        return warehouseService.create(warehouse, auth.getName());
    }

    @GetMapping
    public List<Warehouse> findAll() {
        return warehouseService.findAll();
    }
}
