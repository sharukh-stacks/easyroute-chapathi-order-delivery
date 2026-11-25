package com.easyroute.chapathidelivery.catalog.repository;

import com.easyroute.chapathidelivery.catalog.domain.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByActiveTrueOrderByNameAsc();
    boolean existsByProductCodeIgnoreCase(String productCode);
}
