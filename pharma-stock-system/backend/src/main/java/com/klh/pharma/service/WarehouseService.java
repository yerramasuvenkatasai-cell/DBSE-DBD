package com.klh.pharma.service;

import com.klh.pharma.entity.Warehouse;
import com.klh.pharma.repository.WarehouseRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final AuditService auditService;

    public Warehouse create(Warehouse warehouse, String performedBy) {
        Warehouse saved = warehouseRepository.save(warehouse);
        auditService.log("WAREHOUSE_CREATED", performedBy, "Warehouse: " + saved.getName());
        return saved;
    }

    public List<Warehouse> findAll() {
        return warehouseRepository.findAll();
    }

    public Warehouse findById(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Warehouse not found: " + id));
    }
}
