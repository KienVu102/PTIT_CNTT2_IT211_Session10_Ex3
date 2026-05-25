package com.example.session10_ex3.repository;

import com.example.session10_ex3.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    @Modifying
    @Query("UPDATE Product p SET p.quantity = p.quantity - :qty WHERE p.sku = :sku AND p.quantity >= :qty")
    int decreaseQuantityBySku(@Param("sku") String sku, @Param("qty") Long qty);

    @Query("SELECT p FROM Product p WHERE p.quantity < 5")
    List<Product> findLowStockProducts();
}
