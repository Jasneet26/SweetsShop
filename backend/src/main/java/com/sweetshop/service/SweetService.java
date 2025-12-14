package com.sweetshop.service;

import com.sweetshop.dto.SweetCreateRequest;
import com.sweetshop.dto.SweetResponse;
import com.sweetshop.dto.SweetUpdateRequest;
import com.sweetshop.entity.Sweet;
import com.sweetshop.exception.DuplicateResourceException;
import com.sweetshop.exception.ResourceNotFoundException;
import com.sweetshop.repository.SweetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Sweet Service - Business logic for sweet/candy management.
 * 
 * Design Principles:
 * - Single Responsibility: Only handles sweet-related business logic
 * - Open/Closed: Can be extended without modification
 * - Dependency Inversion: Depends on abstractions (Repository interface)
 */
@Service
@RequiredArgsConstructor
public class SweetService {

    private final SweetRepository sweetRepository;

    /**
     * Create a new sweet (ADMIN only)
     */
    @Transactional
    public SweetResponse createSweet(SweetCreateRequest request) {
        // Check for duplicate name
        if (sweetRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Sweet", "name", request.getName());
        }

        // Build sweet entity
        Sweet sweet = Sweet.builder()
                .name(request.getName())
                .category(request.getCategory())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .isAvailable(true)
                .build();

        // Save and return
        sweet = sweetRepository.save(sweet);
        return mapToResponse(sweet);
    }

    /**
     * Get all sweets
     */
    @Transactional(readOnly = true)
    public List<SweetResponse> getAllSweets() {
        return sweetRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all available sweets (quantity > 0 and isAvailable = true)
     */
    @Transactional(readOnly = true)
    public List<SweetResponse> getAvailableSweets() {
        return sweetRepository.findByIsAvailableTrue().stream()
                .filter(sweet -> sweet.getQuantity() > 0)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get sweet by ID
     */
    @Transactional(readOnly = true)
    public SweetResponse getSweetById(Long id) {
        Sweet sweet = findSweetById(id);
        return mapToResponse(sweet);
    }

    /**
     * Search sweets by name
     */
    @Transactional(readOnly = true)
    public List<SweetResponse> searchByName(String name) {
        return sweetRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Search sweets by category
     */
    @Transactional(readOnly = true)
    public List<SweetResponse> searchByCategory(String category) {
        return sweetRepository.findByCategoryContainingIgnoreCase(category).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Search sweets by price range
     */
    @Transactional(readOnly = true)
    public List<SweetResponse> searchByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return sweetRepository.findByPriceBetween(minPrice, maxPrice).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Advanced search with multiple criteria
     */
    @Transactional(readOnly = true)
    public List<SweetResponse> searchSweets(String name, String category, 
                                            BigDecimal minPrice, BigDecimal maxPrice) {
        return sweetRepository.searchSweets(name, category, minPrice, maxPrice).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all categories
     */
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return sweetRepository.findAllCategories();
    }

    /**
     * Update sweet (ADMIN only)
     */
    @Transactional
    public SweetResponse updateSweet(Long id, SweetUpdateRequest request) {
        Sweet sweet = findSweetById(id);

        // Update only provided fields (Partial Update pattern)
        if (request.getName() != null) {
            // Check for duplicate name (excluding current sweet)
            if (!sweet.getName().equalsIgnoreCase(request.getName()) &&
                sweetRepository.existsByNameIgnoreCase(request.getName())) {
                throw new DuplicateResourceException("Sweet", "name", request.getName());
            }
            sweet.setName(request.getName());
        }

        if (request.getCategory() != null) {
            sweet.setCategory(request.getCategory());
        }

        if (request.getPrice() != null) {
            sweet.setPrice(request.getPrice());
        }

        if (request.getQuantity() != null) {
            sweet.setQuantity(request.getQuantity());
        }

        if (request.getDescription() != null) {
            sweet.setDescription(request.getDescription());
        }

        if (request.getImageUrl() != null) {
            sweet.setImageUrl(request.getImageUrl());
        }

        if (request.getIsAvailable() != null) {
            sweet.setAvailable(request.getIsAvailable());
        }

        sweet = sweetRepository.save(sweet);
        return mapToResponse(sweet);
    }

    /**
     * Delete sweet (ADMIN only)
     */
    @Transactional
    public void deleteSweet(Long id) {
        Sweet sweet = findSweetById(id);
        sweetRepository.delete(sweet);
    }

    /**
     * Restock sweet - increase quantity (ADMIN only)
     */
    @Transactional
    public SweetResponse restockSweet(Long id, int quantity) {
        Sweet sweet = findSweetById(id);
        sweet.increaseQuantity(quantity);
        sweet = sweetRepository.save(sweet);
        return mapToResponse(sweet);
    }

    /**
     * Decrease quantity after purchase
     * Package-private for use by PurchaseService
     */
    @Transactional
    public Sweet decreaseQuantity(Long id, int quantity) {
        Sweet sweet = findSweetById(id);
        sweet.decreaseQuantity(quantity);
        return sweetRepository.save(sweet);
    }

    /**
     * Get sweet entity by ID (internal use)
     */
    public Sweet findSweetById(Long id) {
        return sweetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sweet", "id", id));
    }

    /**
     * Map Sweet entity to SweetResponse DTO
     */
    private SweetResponse mapToResponse(Sweet sweet) {
        return SweetResponse.builder()
                .id(sweet.getId())
                .name(sweet.getName())
                .category(sweet.getCategory())
                .price(sweet.getPrice())
                .quantity(sweet.getQuantity())
                .description(sweet.getDescription())
                .imageUrl(sweet.getImageUrl())
                .isAvailable(sweet.isAvailable())
                .canPurchase(sweet.canPurchase())
                .createdAt(sweet.getCreatedAt())
                .updatedAt(sweet.getUpdatedAt())
                .build();
    }
}
