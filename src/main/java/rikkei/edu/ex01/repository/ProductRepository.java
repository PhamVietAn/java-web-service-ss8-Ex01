package rikkei.edu.ex01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import rikkei.edu.ex01.model.entity.Product;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    @Modifying
    @Query("""
            UPDATE Product p
            SET p.quantity = p.quantity + :quantity
            WHERE p.sku = :sku
            """)
    int increaseQuantity(String sku, Integer quantity);

    @Modifying
    @Query("""
            UPDATE Product p
            SET p.quantity = p.quantity - :quantity
            WHERE p.sku = :sku AND p.quantity >= :quantity
            """)
    int decreaseQuantity(String sku, Integer quantity);

    @Query("""
            SELECT COALESCE(SUM(p.quantity), 0)
            FROM Product p
            """)
    Integer getTotalQuantity();

    @Query("""
            SELECT COALESCE(SUM(p.quantity * p.price), 0)
            FROM Product p
            """)
    Double getTotalValue();
}