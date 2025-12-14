package com.sweetshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for sweet responses.
 * Used to transfer sweet data to clients.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SweetResponse {

    private Long id;
    private String name;
    private String category;
    private BigDecimal price;
    private Integer quantity;
    private String description;
    private String imageUrl;
    private boolean isAvailable;
    private boolean canPurchase;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
