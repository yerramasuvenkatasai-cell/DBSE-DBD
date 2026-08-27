package com.klh.pharma.controller;

import com.klh.pharma.entity.Medicine;
import com.klh.pharma.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;

    @PostMapping
    public Medicine create(@RequestBody Medicine medicine, Authentication auth) {
        return medicineService.create(medicine, auth.getName());
    }

    @GetMapping
    public List<Medicine> findAll() {
        return medicineService.findAll();
    }

    @GetMapping("/{id}")
    public Medicine findById(@PathVariable Long id) {
        return medicineService.findById(id);
    }

    @PutMapping("/{id}")
    public Medicine update(@PathVariable Long id, @RequestBody Medicine medicine, Authentication auth) {
        return medicineService.update(id, medicine, auth.getName());
    }

    @GetMapping("/{id}/stock")
    public Map<String, Object> totalStock(@PathVariable Long id) {
        return Map.of("medicineId", id, "totalStock", medicineService.getTotalStock(id));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, Authentication auth) {
        medicineService.delete(id, auth.getName());
    }
}
