package com.sweetshop.service;

import com.sweetshop.dto.PurchaseRequest;
import com.sweetshop.dto.PurchaseResponse;
import com.sweetshop.entity.Purchase;
import com.sweetshop.entity.Sweet;
import com.sweetshop.entity.User;
import com.sweetshop.exception.InsufficientStockException;
import com.sweetshop.exception.ResourceNotFoundException;
import com.sweetshop.repository.PurchaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Purchase Service - Handles purchase transactions.
 * 
 * Design Decision: Separate service for purchases to maintain
 * Single Responsibility Principle and handle transaction logic.
 */
@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final SweetService sweetService;
    private final AuthService authService;

    /**
     * Process a purchase
     * 
     * @param userId User making the purchase
     * @param request Purchase request containing sweet ID and quantity
     * @return PurchaseResponse with transaction details
     */
    @Transactional
    public PurchaseResponse purchaseSweet(Long userId, PurchaseRequest request) {
        // Get user
        User user = authService.getUserById(userId);

        // Get sweet
        Sweet sweet = sweetService.findSweetById(request.getSweetId());

        // Check if purchase is possible
        if (!sweet.canPurchase()) {
            throw new InsufficientStockException(sweet.getName(), request.getQuantity(), 0);
        }

        // Check quantity
        if (sweet.getQuantity() < request.getQuantity()) {
            throw new InsufficientStockException(
                    sweet.getName(), 
                    request.getQuantity(), 
                    sweet.getQuantity()
            );
        }

        // Decrease inventory
        sweetService.decreaseQuantity(sweet.getId(), request.getQuantity());

        // Create purchase record
        Purchase purchase = Purchase.builder()
                .user(user)
                .sweet(sweet)
                .quantity(request.getQuantity())
                .unitPrice(sweet.getPrice())
                .build();

        purchase = purchaseRepository.save(purchase);

        return mapToResponse(purchase);
    }

    /**
     * Get purchase history for a user
     */
    @Transactional(readOnly = true)
    public List<PurchaseResponse> getUserPurchaseHistory(Long userId) {
        return purchaseRepository.findByUserIdOrderByPurchasedAtDesc(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all purchases (ADMIN)
     */
    @Transactional(readOnly = true)
    public List<PurchaseResponse> getAllPurchases() {
        return purchaseRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get purchase by ID
     */
    @Transactional(readOnly = true)
    public PurchaseResponse getPurchaseById(Long id) {
        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase", "id", id));
        return mapToResponse(purchase);
    }

    /**
     * Map Purchase entity to PurchaseResponse DTO
     */
    private PurchaseResponse mapToResponse(Purchase purchase) {
        return PurchaseResponse.builder()
                .id(purchase.getId())
                .userId(purchase.getUser().getId())
                .username(purchase.getUser().getUsername())
                .sweetId(purchase.getSweet().getId())
                .sweetName(purchase.getSweet().getName())
                .quantity(purchase.getQuantity())
                .unitPrice(purchase.getUnitPrice())
                .totalPrice(purchase.getTotalPrice())
                .purchasedAt(purchase.getPurchasedAt())
                .build();
    }
}
