package com.sweetshop.repository;

import com.sweetshop.entity.Sweet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repository for Sweet entity.
 * Includes custom queries for search functionality.
 */
@Repository
public interface SweetRepository extends JpaRepository<Sweet, Long> {

    /**
     * Find sweets by name containing (case-insensitive)
     */
    List<Sweet> findByNameContainingIgnoreCase(String name);

    /**
     * Find sweets by category (case-insensitive)
     */
    List<Sweet> findByCategoryIgnoreCase(String category);

    /**
     * Find sweets by category containing (case-insensitive)
     */
    List<Sweet> findByCategoryContainingIgnoreCase(String category);

    /**
     * Find sweets within price range
     */
    List<Sweet> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Find sweets with quantity greater than zero (available for purchase)
     */
    List<Sweet> findByQuantityGreaterThan(Integer quantity);

    /**
     * Find available sweets
     */
    List<Sweet> findByIsAvailableTrue();

    /**
     * Complex search query combining multiple criteria
     */
    @Query("SELECT s FROM Sweet s WHERE " +
           "(:name IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:category IS NULL OR LOWER(s.category) LIKE LOWER(CONCAT('%', :category, '%'))) AND " +
           "(:minPrice IS NULL OR s.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR s.price <= :maxPrice) AND " +
           "s.isAvailable = true")
    List<Sweet> searchSweets(
            @Param("name") String name,
            @Param("category") String category,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice
    );

    /**
     * Get all distinct categories
     */
    @Query("SELECT DISTINCT s.category FROM Sweet s ORDER BY s.category")
    List<String> findAllCategories();

    /**
     * Check if sweet name already exists
     */
    boolean existsByNameIgnoreCase(String name);
}
