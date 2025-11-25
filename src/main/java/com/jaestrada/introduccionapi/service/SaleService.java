package com.jaestrada.introduccionapi.service;

import com.jaestrada.introduccionapi.dto.*;
import com.jaestrada.introduccionapi.entity.Branch;
import com.jaestrada.introduccionapi.entity.Product;
import com.jaestrada.introduccionapi.entity.Sale;
import com.jaestrada.introduccionapi.entity.SaleDetail;
import com.jaestrada.introduccionapi.exception.ResourceNotFoundException;
import com.jaestrada.introduccionapi.repository.BranchRepository;
import com.jaestrada.introduccionapi.repository.ProductRepository;
import com.jaestrada.introduccionapi.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SaleService {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public SaleResponseDTO createSale(SaleRequestDTO saleRequestDTO) {
        // Validar sucursal
        Branch branch = branchRepository.findById(saleRequestDTO.getBranchId())
                .orElseThrow(() -> new ResourceNotFoundException("Sucursal no encontrada con ID: " + saleRequestDTO.getBranchId()));

        // Crear venta
        Sale sale = new Sale();
        sale.setBranch(branch);
        sale.setSaleDate(LocalDateTime.now());

        // Crear detalles y calcular total
        BigDecimal total = BigDecimal.ZERO;
        List<SaleDetail> details = new ArrayList<>();

        for (SaleDetailRequestDTO detailRequest : saleRequestDTO.getDetails()) {
            Product product = productRepository.findById(detailRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + detailRequest.getProductId()));

            SaleDetail detail = new SaleDetail();
            detail.setSale(sale);
            detail.setProduct(product);
            detail.setQuantity(detailRequest.getQuantity());
            detail.setUnitPrice(product.getPrice()); // Toma el precio actual del producto
            detail.calculateSubtotal();

            details.add(detail);
            total = total.add(detail.getSubtotal());
        }

        sale.setSaleDetails(details);
        sale.setTotal(total);

        Sale savedSale = saleRepository.save(sale);
        return convertToResponseDTO(savedSale);
    }

    @Transactional(readOnly = true)
    public List<SaleResponseDTO> getAllSales() {
        return saleRepository.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SaleResponseDTO getSaleById(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con ID: " + id));
        return convertToResponseDTO(sale);
    }

    @Transactional(readOnly = true)
    public List<SaleResponseDTO> getSalesByBranch(Long branchId) {
        return saleRepository.findByBranchBranchId(branchId).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    private SaleResponseDTO convertToResponseDTO(Sale sale) {
        SaleResponseDTO dto = new SaleResponseDTO();
        dto.setSaleId(sale.getSaleId());
        dto.setBranchId(sale.getBranch().getBranchId());
        dto.setBranchName(sale.getBranch().getName());
        dto.setSaleDate(sale.getSaleDate());
        dto.setTotal(sale.getTotal());

        List<SaleDetailResponseDTO> detailDTOs = sale.getSaleDetails().stream()
                .map(this::convertDetailToDTO)
                .collect(Collectors.toList());
        dto.setDetails(detailDTOs);

        return dto;
    }

    private SaleDetailResponseDTO convertDetailToDTO(SaleDetail detail) {
        SaleDetailResponseDTO dto = new SaleDetailResponseDTO();
        dto.setProductId(detail.getProduct().getProductId());
        dto.setProductName(detail.getProduct().getName());
        dto.setQuantity(detail.getQuantity());
        dto.setUnitPrice(detail.getUnitPrice());
        dto.setSubtotal(detail.getSubtotal());
        return dto;
    }
}
