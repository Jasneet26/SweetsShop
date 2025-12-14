package com.sweetshop.repository;

import com.sweetshop.entity.Purchase;
import com.sweetshop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Purchase entity.
 */
@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    /**
     * Find purchases by user
     */
    List<Purchase> findByUserOrderByPurchasedAtDesc(User user);

    /**
     * Find purchases by user ID
     */
    List<Purchase> findByUserIdOrderByPurchasedAtDesc(Long userId);

    /**
     * Find purchases within date range
     */
    List<Purchase> findByPurchasedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Find purchases by sweet ID
     */
    List<Purchase> findBySweetId(Long sweetId);

    /**
     * Get total purchases count for a user
     */
    @Query("SELECT COUNT(p) FROM Purchase p WHERE p.user.id = :userId")
    Long countByUserId(@Param("userId") Long userId);
}
