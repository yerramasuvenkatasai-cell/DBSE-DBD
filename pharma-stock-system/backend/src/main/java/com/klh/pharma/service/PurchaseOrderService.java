package com.klh.pharma.service;

import com.klh.pharma.dto.PurchaseOrderRequest;
import com.klh.pharma.dto.ReceivePOItemRequest;
import com.klh.pharma.entity.*;
import com.klh.pharma.kafka.StockEventMessage;
import com.klh.pharma.kafka.StockEventProducer;
import com.klh.pharma.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final SupplierRepository supplierRepository;
    private final MedicineRepository medicineRepository;
    private final BatchRepository batchRepository;
    private final WarehouseRepository warehouseRepository;
    private final AuditService auditService;
    private final StockEventProducer stockEventProducer;

    @Transactional
    public PurchaseOrder create(PurchaseOrderRequest request, String performedBy) {
        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new EntityNotFoundException("Supplier not found"));

        PurchaseOrder po = PurchaseOrder.builder()
                .poNumber("PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .supplier(supplier)
                .expectedDeliveryDate(request.getExpectedDeliveryDate())
                .createdBy(performedBy)
                .build();

        for (PurchaseOrderRequest.Item item : request.getItems()) {
            Medicine medicine = medicineRepository.findById(item.getMedicineId())
                    .orElseThrow(() -> new EntityNotFoundException("Medicine not found: " + item.getMedicineId()));
            PurchaseOrderItem poItem = PurchaseOrderItem.builder()
                    .purchaseOrder(po)
                    .medicine(medicine)
                    .orderedQuantity(item.getQuantity())
                    .unitPrice(item.getUnitPrice())
                    .build();
            po.getItems().add(poItem);
        }

        PurchaseOrder saved = purchaseOrderRepository.save(po);
        auditService.log("PO_CREATED", performedBy, "PO " + saved.getPoNumber() + " to " + supplier.getName());
        return saved;
    }

    public List<PurchaseOrder> findAll() {
        return purchaseOrderRepository.findAll();
    }

    public PurchaseOrder findById(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Purchase order not found: " + id));
    }

    public PurchaseOrder updateStatus(Long id, PurchaseOrder.Status status, String performedBy) {
        PurchaseOrder po = findById(id);
        po.setStatus(status);
        PurchaseOrder saved = purchaseOrderRepository.save(po);
        auditService.log("PO_STATUS_UPDATED", performedBy, "PO " + saved.getPoNumber() + " -> " + status);
        return saved;
    }

    /**
     * Receiving goods against a PO line item creates/increments a batch and
     * automatically records a STOCK_IN transaction, closing the loop between
     * procurement and inventory.
     */
    @Transactional
    public Batch receiveItem(ReceivePOItemRequest request, String performedBy) {
        PurchaseOrderItem item = purchaseOrderItemRepository.findById(request.getPoItemId())
                .orElseThrow(() -> new EntityNotFoundException("PO item not found"));
        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new EntityNotFoundException("Warehouse not found"));

        item.setReceivedQuantity(item.getReceivedQuantity() + request.getReceivedQuantity());
        purchaseOrderItemRepository.save(item);

        Batch batch = Batch.builder()
                .batchNumber(request.getBatchNumber())
                .medicine(item.getMedicine())
                .supplier(item.getPurchaseOrder().getSupplier())
                .warehouse(warehouse)
                .manufactureDate(request.getManufactureDate())
                .expiryDate(request.getExpiryDate())
                .quantity(request.getReceivedQuantity())
                .unitPrice(item.getUnitPrice())
                .build();
        Batch savedBatch = batchRepository.save(batch);

        // Update PO status
        PurchaseOrder po = item.getPurchaseOrder();
        boolean fullyReceived = po.getItems().stream()
                .allMatch(i -> i.getReceivedQuantity() >= i.getOrderedQuantity());
        po.setStatus(fullyReceived ? PurchaseOrder.Status.RECEIVED : PurchaseOrder.Status.PARTIALLY_RECEIVED);
        purchaseOrderRepository.save(po);

        auditService.log("PO_ITEM_RECEIVED", performedBy,
                "PO " + po.getPoNumber() + " item " + item.getMedicine().getName()
                        + " qty=" + request.getReceivedQuantity() + " -> batch " + savedBatch.getBatchNumber());

        stockEventProducer.publishStockEvent(new StockEventMessage(
                "PO_RECEIVED",
                item.getMedicine().getId(),
                item.getMedicine().getName(),
                savedBatch.getId(),
                savedBatch.getBatchNumber(),
                request.getReceivedQuantity(),
                "Goods received against " + po.getPoNumber(),
                performedBy,
                LocalDateTime.now()
        ));

        return savedBatch;
    }
}
