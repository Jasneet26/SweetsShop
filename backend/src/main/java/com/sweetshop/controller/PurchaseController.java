package com.sweetshop.controller;

import com.sweetshop.dto.ApiResponse;
import com.sweetshop.dto.PurchaseRequest;
import com.sweetshop.dto.PurchaseResponse;
import com.sweetshop.entity.User;
import com.sweetshop.service.PurchaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Purchase Controller - REST API for purchase operations.
 * 
 * API Endpoints:
 * POST /api/purchases          - Make a purchase (authenticated)
 * GET  /api/purchases          - Get user's purchase history (authenticated)
 * GET  /api/purchases/all      - Get all purchases (ADMIN only)
 * GET  /api/purchases/{id}     - Get purchase by ID (authenticated)
 */
@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    /**
     * Make a purchase
     * 
     * POST /api/purchases
     * Authorization: Bearer <token>
     * 
     * Request Body:
     * {
     *   "sweetId": 1,
     *   "quantity": 2
     * }
     * 
     * Response:
     * {
     *   "id": 1,
     *   "userId": 1,
     *   "username": "john_doe",
     *   "sweetId": 1,
     *   "sweetName": "Chocolate Truffle",
     *   "quantity": 2,
     *   "unitPrice": 5.99,
     *   "totalPrice": 11.98,
     *   "purchasedAt": "2024-01-15T10:30:00"
     * }
     */
    @PostMapping
    public ResponseEntity<ApiResponse<PurchaseResponse>> purchaseSweet(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PurchaseRequest request) {
        PurchaseResponse purchase = purchaseService.purchaseSweet(user.getId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(purchase, "Purchase successful"));
    }

    /**
     * Get current user's purchase history
     * 
     * GET /api/purchases
     * Authorization: Bearer <token>
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<PurchaseResponse>>> getUserPurchaseHistory(
            @AuthenticationPrincipal User user) {
        List<PurchaseResponse> purchases = purchaseService.getUserPurchaseHistory(user.getId());
        return ResponseEntity.ok(ApiResponse.success(purchases, "Purchase history retrieved"));
    }

    /**
     * Get all purchases (ADMIN only)
     * 
     * GET /api/purchases/all
     * Authorization: Bearer <token> (Admin role required)
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PurchaseResponse>>> getAllPurchases() {
        List<PurchaseResponse> purchases = purchaseService.getAllPurchases();
        return ResponseEntity.ok(ApiResponse.success(purchases, "All purchases retrieved"));
    }

    /**
     * Get purchase by ID
     * 
     * GET /api/purchases/{id}
     * Authorization: Bearer <token>
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PurchaseResponse>> getPurchaseById(@PathVariable Long id) {
        PurchaseResponse purchase = purchaseService.getPurchaseById(id);
        return ResponseEntity.ok(ApiResponse.success(purchase, "Purchase retrieved"));
    }
}
