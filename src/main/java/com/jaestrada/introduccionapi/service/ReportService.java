package com.jaestrada.introduccionapi.service;

import com.jaestrada.introduccionapi.entity.Sale;
import com.jaestrada.introduccionapi.entity.SaleDetail;
import com.jaestrada.introduccionapi.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    @Autowired
    private SaleRepository saleRepository;

    @Transactional(readOnly = true)
    public Map<String, Object> getBranchSalesReport(Long branchId, LocalDateTime start, LocalDateTime end) {
        List<Sale> sales = saleRepository.findByBranchAndDateRange(branchId, start, end);
        
        BigDecimal totalIncome = sales.stream()
                .map(Sale::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> report = new HashMap<>();
        report.put("branchId", branchId);
        report.put("startDate", start);
        report.put("endDate", end);
        report.put("totalSales", sales.size());
        report.put("totalIncome", totalIncome);
        report.put("sales", sales);
        
        return report;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTopProducts(int limit) {
        List<Sale> allSales = saleRepository.findAll();
        
        // Agrupar por producto y sumar cantidades
        Map<Long, ProductSummary> productSummaries = new HashMap<>();
        
        for (Sale sale : allSales) {
            for (SaleDetail detail : sale.getSaleDetails()) {
                Long productId = detail.getProduct().getProductId();
                productSummaries.putIfAbsent(productId, new ProductSummary(
                        productId,
                        detail.getProduct().getName(),
                        0,
                        BigDecimal.ZERO
                ));
                
                ProductSummary summary = productSummaries.get(productId);
                summary.totalQuantity += detail.getQuantity();
                summary.totalRevenue = summary.totalRevenue.add(detail.getSubtotal());
            }
        }
        
        // Ordenar por cantidad vendida y limitar
        return productSummaries.values().stream()
                .sorted((a, b) -> Integer.compare(b.totalQuantity, a.totalQuantity))
                .limit(limit)
                .map(ps -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("productId", ps.productId);
                    map.put("productName", ps.productName);
                    map.put("totalQuantity", ps.totalQuantity);
                    map.put("totalRevenue", ps.totalRevenue);
                    return map;
                })
                .collect(Collectors.toList());
    }

    private static class ProductSummary {
        Long productId;
        String productName;
        int totalQuantity;
        BigDecimal totalRevenue;

        ProductSummary(Long productId, String productName, int totalQuantity, BigDecimal totalRevenue) {
            this.productId = productId;
            this.productName = productName;
            this.totalQuantity = totalQuantity;
            this.totalRevenue = totalRevenue;
        }
    }
}
