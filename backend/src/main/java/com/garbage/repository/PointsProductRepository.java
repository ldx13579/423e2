package com.garbage.repository;

import com.garbage.entity.PointsProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PointsProductRepository extends JpaRepository<PointsProduct, Long> {
    List<PointsProduct> findByAvailableTrueOrderBySortAsc();
    List<PointsProduct> findByAvailableTrueAndTypeOrderBySortAsc(PointsProduct.ProductType type);
}
