package com.klh.pharma.repository;

import com.klh.pharma.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {
    List<StockTransaction> findByBatchIdOrderByTimestampDesc(Long batchId);
}
