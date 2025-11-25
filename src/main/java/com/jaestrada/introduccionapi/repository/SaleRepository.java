package com.jaestrada.introduccionapi.repository;

import com.jaestrada.introduccionapi.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findByBranchBranchId(Long branchId);
    
    @Query("SELECT s FROM Sale s WHERE s.branch.branchId = :branchId AND s.saleDate BETWEEN :start AND :end")
    List<Sale> findByBranchAndDateRange(@Param("branchId") Long branchId, 
                                        @Param("start") LocalDateTime start, 
                                        @Param("end") LocalDateTime end);
}
