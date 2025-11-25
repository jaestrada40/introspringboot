package com.jaestrada.introduccionapi.controller;

import com.jaestrada.introduccionapi.dto.SaleRequestDTO;
import com.jaestrada.introduccionapi.dto.SaleResponseDTO;
import com.jaestrada.introduccionapi.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sales")
public class SaleController {

    @Autowired
    private SaleService saleService;

    @PostMapping
    public ResponseEntity<SaleResponseDTO> createSale(@RequestBody SaleRequestDTO saleRequestDTO) {
        SaleResponseDTO created = saleService.createSale(saleRequestDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<SaleResponseDTO>> getAllSales() {
        List<SaleResponseDTO> sales = saleService.getAllSales();
        return ResponseEntity.ok(sales);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleResponseDTO> getSaleById(@PathVariable Long id) {
        SaleResponseDTO sale = saleService.getSaleById(id);
        return ResponseEntity.ok(sale);
    }

    @GetMapping("/branch/{branchId}")
    public ResponseEntity<List<SaleResponseDTO>> getSalesByBranch(@PathVariable Long branchId) {
        List<SaleResponseDTO> sales = saleService.getSalesByBranch(branchId);
        return ResponseEntity.ok(sales);
    }
}
