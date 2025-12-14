package com.sweetshop.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit Tests for Sweet Entity
 * 
 * Tests business logic methods in the Sweet entity
 */
class SweetTest {

    @Nested
    @DisplayName("canPurchase Tests")
    class CanPurchaseTests {

        @Test
        @DisplayName("Should return true when available and has quantity")
        void canPurchase_WhenAvailableAndHasStock_ShouldReturnTrue() {
            // Given
            Sweet sweet = Sweet.builder()
                    .isAvailable(true)
                    .quantity(10)
                    .build();

            // When/Then
            assertThat(sweet.canPurchase()).isTrue();
        }

        @Test
        @DisplayName("Should return false when quantity is zero")
        void canPurchase_WhenOutOfStock_ShouldReturnFalse() {
            // Given
            Sweet sweet = Sweet.builder()
                    .isAvailable(true)
                    .quantity(0)
                    .build();

            // When/Then
            assertThat(sweet.canPurchase()).isFalse();
        }

        @Test
        @DisplayName("Should return false when not available")
        void canPurchase_WhenNotAvailable_ShouldReturnFalse() {
            // Given
            Sweet sweet = Sweet.builder()
                    .isAvailable(false)
                    .quantity(10)
                    .build();

            // When/Then
            assertThat(sweet.canPurchase()).isFalse();
        }
    }

    @Nested
    @DisplayName("decreaseQuantity Tests")
    class DecreaseQuantityTests {

        @Test
        @DisplayName("Should decrease quantity successfully")
        void decreaseQuantity_WhenSufficientStock_ShouldDecrease() {
            // Given
            Sweet sweet = Sweet.builder()
                    .quantity(100)
                    .build();

            // When
            sweet.decreaseQuantity(30);

            // Then
            assertThat(sweet.getQuantity()).isEqualTo(70);
        }

        @Test
        @DisplayName("Should throw exception when insufficient stock")
        void decreaseQuantity_WhenInsufficientStock_ShouldThrowException() {
            // Given
            Sweet sweet = Sweet.builder()
                    .quantity(5)
                    .build();

            // When/Then
            assertThatThrownBy(() -> sweet.decreaseQuantity(10))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Insufficient");
        }

        @Test
        @DisplayName("Should throw exception for negative amount")
        void decreaseQuantity_WithNegativeAmount_ShouldThrowException() {
            // Given
            Sweet sweet = Sweet.builder()
                    .quantity(100)
                    .build();

            // When/Then
            assertThatThrownBy(() -> sweet.decreaseQuantity(-5))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("positive");
        }

        @Test
        @DisplayName("Should throw exception for zero amount")
        void decreaseQuantity_WithZeroAmount_ShouldThrowException() {
            // Given
            Sweet sweet = Sweet.builder()
                    .quantity(100)
                    .build();

            // When/Then
            assertThatThrownBy(() -> sweet.decreaseQuantity(0))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("increaseQuantity Tests")
    class IncreaseQuantityTests {

        @Test
        @DisplayName("Should increase quantity successfully")
        void increaseQuantity_ShouldIncrease() {
            // Given
            Sweet sweet = Sweet.builder()
                    .quantity(100)
                    .build();

            // When
            sweet.increaseQuantity(50);

            // Then
            assertThat(sweet.getQuantity()).isEqualTo(150);
        }

        @Test
        @DisplayName("Should throw exception for negative amount")
        void increaseQuantity_WithNegativeAmount_ShouldThrowException() {
            // Given
            Sweet sweet = Sweet.builder()
                    .quantity(100)
                    .build();

            // When/Then
            assertThatThrownBy(() -> sweet.increaseQuantity(-10))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
