package com.klh.pharma.repository;

import com.klh.pharma.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BatchRepository extends JpaRepository<Batch, Long> {
    List<Batch> findByMedicineId(Long medicineId);
    List<Batch> findByExpiryDateBeforeAndQuantityGreaterThan(LocalDate date, Integer quantity);
    List<Batch> findByExpiryDateBetweenAndQuantityGreaterThan(LocalDate start, LocalDate end, Integer quantity);

    @org.springframework.data.jpa.repository.Query(
        "SELECT COALESCE(SUM(b.quantity), 0) FROM Batch b WHERE b.medicine.id = :medicineId")
    Integer getTotalStockForMedicine(Long medicineId);
}
