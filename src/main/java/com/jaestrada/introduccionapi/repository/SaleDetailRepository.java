package com.jaestrada.introduccionapi.repository;

import com.jaestrada.introduccionapi.entity.SaleDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleDetailRepository extends JpaRepository<SaleDetail, Long> {
    
    @Query("SELECT sd FROM SaleDetail sd WHERE sd.product.productId = :productId")
    List<SaleDetail> findByProductId(@Param("productId") Long productId);
}
