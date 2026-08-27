package com.klh.pharma.service;

import com.klh.pharma.entity.Medicine;
import com.klh.pharma.repository.BatchRepository;
import com.klh.pharma.repository.MedicineRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final BatchRepository batchRepository;
    private final AuditService auditService;

    public Medicine create(Medicine medicine, String performedBy) {
        Medicine saved = medicineRepository.save(medicine);
        auditService.log("MEDICINE_REGISTERED", performedBy, "Medicine: " + saved.getName());
        return saved;
    }

    public List<Medicine> findAll() {
        return medicineRepository.findAll();
    }

    public Medicine findById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Medicine not found: " + id));
    }

    public Medicine update(Long id, Medicine updated, String performedBy) {
        Medicine existing = findById(id);
        existing.setName(updated.getName());
        existing.setGenericName(updated.getGenericName());
        existing.setManufacturer(updated.getManufacturer());
        existing.setDosageForm(updated.getDosageForm());
        existing.setStrength(updated.getStrength());
        existing.setCategory(updated.getCategory());
        existing.setReorderLevel(updated.getReorderLevel());
        Medicine saved = medicineRepository.save(existing);
        auditService.log("MEDICINE_UPDATED", performedBy, "Medicine: " + saved.getName());
        return saved;
    }

    @Transactional(readOnly = true)
    public int getTotalStock(Long medicineId) {
        Integer total = batchRepository.getTotalStockForMedicine(medicineId);
        return total == null ? 0 : total;
    }

    public void delete(Long id, String performedBy) {
        Medicine medicine = findById(id);
        medicineRepository.delete(medicine);
        auditService.log("MEDICINE_DELETED", performedBy, "Medicine: " + medicine.getName());
    }
}
