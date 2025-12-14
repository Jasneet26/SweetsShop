package com.sweetshop.controller;

import com.sweetshop.dto.*;
import com.sweetshop.service.SweetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Sweet Controller - REST API for sweet management.
 * 
 * API Endpoints:
 * GET    /api/sweets           - Get all sweets (authenticated)
 * GET    /api/sweets/{id}      - Get sweet by ID (authenticated)
 * GET    /api/sweets/search    - Search sweets (authenticated)
 * GET    /api/sweets/available - Get available sweets (authenticated)
 * GET    /api/categories       - Get all categories (authenticated)
 * POST   /api/sweets           - Create sweet (ADMIN only)
 * PUT    /api/sweets/{id}      - Update sweet (ADMIN only)
 * DELETE /api/sweets/{id}      - Delete sweet (ADMIN only)
 * PATCH  /api/sweets/{id}/restock - Restock sweet (ADMIN only)
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SweetController {

    private final SweetService sweetService;

    /**
     * Get all sweets
     * 
     * GET /api/sweets
     * Authorization: Bearer <token>
     */
    @GetMapping("/sweets")
    public ResponseEntity<ApiResponse<List<SweetResponse>>> getAllSweets() {
        List<SweetResponse> sweets = sweetService.getAllSweets();
        return ResponseEntity.ok(ApiResponse.success(sweets, "Sweets retrieved successfully"));
    }

    /**
     * Get available sweets only (quantity > 0)
     * 
     * GET /api/sweets/available
     * Authorization: Bearer <token>
     */
    @GetMapping("/sweets/available")
    public ResponseEntity<ApiResponse<List<SweetResponse>>> getAvailableSweets() {
        List<SweetResponse> sweets = sweetService.getAvailableSweets();
        return ResponseEntity.ok(ApiResponse.success(sweets, "Available sweets retrieved successfully"));
    }

    /**
     * Get sweet by ID
     * 
     * GET /api/sweets/{id}
     * Authorization: Bearer <token>
     */
    @GetMapping("/sweets/{id}")
    public ResponseEntity<ApiResponse<SweetResponse>> getSweetById(@PathVariable Long id) {
        SweetResponse sweet = sweetService.getSweetById(id);
        return ResponseEntity.ok(ApiResponse.success(sweet, "Sweet retrieved successfully"));
    }

    /**
     * Search sweets with multiple criteria
     * 
     * GET /api/sweets/search?name=chocolate&category=candy&minPrice=1.00&maxPrice=10.00
     * Authorization: Bearer <token>
     * 
     * All parameters are optional
     */
    @GetMapping("/sweets/search")
    public ResponseEntity<ApiResponse<List<SweetResponse>>> searchSweets(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        
        List<SweetResponse> sweets = sweetService.searchSweets(name, category, minPrice, maxPrice);
        return ResponseEntity.ok(ApiResponse.success(sweets, "Search results retrieved"));
    }

    /**
     * Get all categories
     * 
     * GET /api/categories
     * Authorization: Bearer <token>
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<String>>> getAllCategories() {
        List<String> categories = sweetService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success(categories, "Categories retrieved successfully"));
    }

    /**
     * Create a new sweet (ADMIN only)
     * 
     * POST /api/sweets
     * Authorization: Bearer <token> (Admin role required)
     * 
     * Request Body:
     * {
     *   "name": "Chocolate Truffle",
     *   "category": "Chocolate",
     *   "price": 5.99,
     *   "quantity": 100,
     *   "description": "Rich dark chocolate truffle",
     *   "imageUrl": "https://example.com/truffle.jpg"
     * }
     */
    @PostMapping("/sweets")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SweetResponse>> createSweet(
            @Valid @RequestBody SweetCreateRequest request) {
        SweetResponse sweet = sweetService.createSweet(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(sweet, "Sweet created successfully"));
    }

    /**
     * Update a sweet (ADMIN only)
     * 
     * PUT /api/sweets/{id}
     * Authorization: Bearer <token> (Admin role required)
     * 
     * Request Body (all fields optional):
     * {
     *   "name": "Updated Name",
     *   "price": 6.99
     * }
     */
    @PutMapping("/sweets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SweetResponse>> updateSweet(
            @PathVariable Long id,
            @Valid @RequestBody SweetUpdateRequest request) {
        SweetResponse sweet = sweetService.updateSweet(id, request);
        return ResponseEntity.ok(ApiResponse.success(sweet, "Sweet updated successfully"));
    }

    /**
     * Delete a sweet (ADMIN only)
     * 
     * DELETE /api/sweets/{id}
     * Authorization: Bearer <token> (Admin role required)
     */
    @DeleteMapping("/sweets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSweet(@PathVariable Long id) {
        sweetService.deleteSweet(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Sweet deleted successfully"));
    }

    /**
     * Restock a sweet (ADMIN only)
     * 
     * PATCH /api/sweets/{id}/restock
     * Authorization: Bearer <token> (Admin role required)
     * 
     * Request Body:
     * {
     *   "quantity": 50
     * }
     */
    @PatchMapping("/sweets/{id}/restock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SweetResponse>> restockSweet(
            @PathVariable Long id,
            @Valid @RequestBody RestockRequest request) {
        SweetResponse sweet = sweetService.restockSweet(id, request.getQuantity());
        return ResponseEntity.ok(ApiResponse.success(sweet, "Sweet restocked successfully"));
    }
}
