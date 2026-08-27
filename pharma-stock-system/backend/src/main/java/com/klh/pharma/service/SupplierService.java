package com.klh.pharma.service;

import com.klh.pharma.entity.Supplier;
import com.klh.pharma.repository.SupplierRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final AuditService auditService;

    public Supplier create(Supplier supplier, String performedBy) {
        Supplier saved = supplierRepository.save(supplier);
        auditService.log("SUPPLIER_CREATED", performedBy, "Supplier: " + saved.getName());
        return saved;
    }

    public List<Supplier> findAll() {
        return supplierRepository.findAll();
    }

    public Supplier findById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Supplier not found: " + id));
    }

    public Supplier update(Long id, Supplier updated, String performedBy) {
        Supplier existing = findById(id);
        existing.setName(updated.getName());
        existing.setContactPerson(updated.getContactPerson());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setAddress(updated.getAddress());
        existing.setLicenseNumber(updated.getLicenseNumber());
        existing.setActive(updated.isActive());
        Supplier saved = supplierRepository.save(existing);
        auditService.log("SUPPLIER_UPDATED", performedBy, "Supplier: " + saved.getName());
        return saved;
    }

    public void delete(Long id, String performedBy) {
        Supplier supplier = findById(id);
        supplierRepository.delete(supplier);
        auditService.log("SUPPLIER_DELETED", performedBy, "Supplier: " + supplier.getName());
    }
}
