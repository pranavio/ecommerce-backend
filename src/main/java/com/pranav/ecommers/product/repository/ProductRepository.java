package com.pranav.ecommers.product.repository;

import com.pranav.ecommers.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository  extends JpaRepository<Product, Long> {
    List<Product> findByActiveTrue();
    @Query("""
    SELECT p FROM products p
    WHERE p.active = true
      AND p.stockQuantity > 0
      AND LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
    """)
    List<Product> searchProducts(@Param("keyword") String keyword);
    @Modifying
    @Query("""
    UPDATE products p
    SET p.stockQuantity = p.stockQuantity - :quantity
    WHERE p.id = :productId
      AND p.stockQuantity >= :quantity
      AND p.active = true
""")
    int reduceStock(
            @Param("productId") Long productId,
            @Param("quantity") Integer quantity
    );
}
