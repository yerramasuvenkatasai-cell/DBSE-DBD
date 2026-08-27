package com.klh.pharma.controller;

import com.klh.pharma.dto.PurchaseOrderRequest;
import com.klh.pharma.dto.ReceivePOItemRequest;
import com.klh.pharma.entity.Batch;
import com.klh.pharma.entity.PurchaseOrder;
import com.klh.pharma.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @PostMapping
    public PurchaseOrder create(@RequestBody PurchaseOrderRequest request, Authentication auth) {
        return purchaseOrderService.create(request, auth.getName());
    }

    @GetMapping
    public List<PurchaseOrder> findAll() {
        return purchaseOrderService.findAll();
    }

    @GetMapping("/{id}")
    public PurchaseOrder findById(@PathVariable Long id) {
        return purchaseOrderService.findById(id);
    }

    @PatchMapping("/{id}/status")
    public PurchaseOrder updateStatus(@PathVariable Long id, @RequestParam PurchaseOrder.Status status, Authentication auth) {
        return purchaseOrderService.updateStatus(id, status, auth.getName());
    }

    @PostMapping("/receive")
    public Batch receiveItem(@RequestBody ReceivePOItemRequest request, Authentication auth) {
        return purchaseOrderService.receiveItem(request, auth.getName());
    }
}
