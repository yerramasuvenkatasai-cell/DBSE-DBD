package com.klh.pharma.service;

import com.klh.pharma.dto.BatchCreateRequest;
import com.klh.pharma.entity.Batch;
import com.klh.pharma.entity.Medicine;
import com.klh.pharma.entity.Supplier;
import com.klh.pharma.entity.Warehouse;
import com.klh.pharma.repository.BatchRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchRepository batchRepository;
    private final MedicineService medicineService;
    private final SupplierService supplierService;
    private final WarehouseService warehouseService;
    private final AuditService auditService;

    public Batch registerBatch(BatchCreateRequest request, String performedBy) {
        Medicine medicine = medicineService.findById(request.getMedicineId());
        Warehouse warehouse = warehouseService.findById(request.getWarehouseId());
        Supplier supplier = request.getSupplierId() != null
                ? supplierService.findById(request.getSupplierId())
                : null;

        Batch batch = Batch.builder()
                .batchNumber(request.getBatchNumber())
                .medicine(medicine)
                .supplier(supplier)
                .warehouse(warehouse)
                .manufactureDate(request.getManufactureDate())
                .expiryDate(request.getExpiryDate())
                .quantity(request.getQuantity())
                .unitPrice(request.getUnitPrice())
                .build();

        Batch saved = batchRepository.save(batch);
        auditService.log("BATCH_REGISTERED", performedBy,
                "Batch " + saved.getBatchNumber() + " for " + medicine.getName() + " qty=" + saved.getQuantity());
        return saved;
    }

    public List<Batch> findAll() {
        return batchRepository.findAll();
    }

    public Batch findById(Long id) {
        return batchRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Batch not found: " + id));
    }

    public List<Batch> findByMedicine(Long medicineId) {
        return batchRepository.findByMedicineId(medicineId);
    }

    public List<Batch> findExpired() {
        return batchRepository.findByExpiryDateBeforeAndQuantityGreaterThan(java.time.LocalDate.now(), 0);
    }

    public List<Batch> findExpiringWithin(int days) {
        java.time.LocalDate today = java.time.LocalDate.now();
        return batchRepository.findByExpiryDateBetweenAndQuantityGreaterThan(today, today.plusDays(days), 0);
    }
}
