package com.sweetshop.service;

import com.sweetshop.dto.SweetCreateRequest;
import com.sweetshop.dto.SweetResponse;
import com.sweetshop.dto.SweetUpdateRequest;
import com.sweetshop.entity.Sweet;
import com.sweetshop.exception.DuplicateResourceException;
import com.sweetshop.exception.ResourceNotFoundException;
import com.sweetshop.repository.SweetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

/**
 * Unit Tests for SweetService
 * 
 * Testing Strategy: TDD - Red → Green → Refactor
 * Uses BDD-style assertions (given-when-then)
 */
@ExtendWith(MockitoExtension.class)
class SweetServiceTest {

    @Mock
    private SweetRepository sweetRepository;

    @InjectMocks
    private SweetService sweetService;

    private Sweet testSweet;
    private SweetCreateRequest createRequest;
    private SweetUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        // Setup test data
        testSweet = Sweet.builder()
                .id(1L)
                .name("Chocolate Truffle")
                .category("Chocolate")
                .price(new BigDecimal("5.99"))
                .quantity(100)
                .description("Delicious chocolate truffle")
                .isAvailable(true)
                .build();

        createRequest = SweetCreateRequest.builder()
                .name("Chocolate Truffle")
                .category("Chocolate")
                .price(new BigDecimal("5.99"))
                .quantity(100)
                .description("Delicious chocolate truffle")
                .build();

        updateRequest = SweetUpdateRequest.builder()
                .name("Updated Truffle")
                .price(new BigDecimal("6.99"))
                .build();
    }

    @Nested
    @DisplayName("Create Sweet Tests")
    class CreateSweetTests {

        @Test
        @DisplayName("Should create sweet successfully when name is unique")
        void createSweet_WhenNameIsUnique_ShouldReturnCreatedSweet() {
            // Given
            given(sweetRepository.existsByNameIgnoreCase(createRequest.getName())).willReturn(false);
            given(sweetRepository.save(any(Sweet.class))).willReturn(testSweet);

            // When
            SweetResponse result = sweetService.createSweet(createRequest);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo(testSweet.getName());
            assertThat(result.getCategory()).isEqualTo(testSweet.getCategory());
            assertThat(result.getPrice()).isEqualByComparingTo(testSweet.getPrice());
            assertThat(result.getQuantity()).isEqualTo(testSweet.getQuantity());
            
            then(sweetRepository).should().existsByNameIgnoreCase(createRequest.getName());
            then(sweetRepository).should().save(any(Sweet.class));
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when name already exists")
        void createSweet_WhenNameExists_ShouldThrowException() {
            // Given
            given(sweetRepository.existsByNameIgnoreCase(createRequest.getName())).willReturn(true);

            // When/Then
            assertThatThrownBy(() -> sweetService.createSweet(createRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("Sweet")
                    .hasMessageContaining(createRequest.getName());

            then(sweetRepository).should(never()).save(any(Sweet.class));
        }
    }

    @Nested
    @DisplayName("Get Sweet Tests")
    class GetSweetTests {

        @Test
        @DisplayName("Should return all sweets")
        void getAllSweets_ShouldReturnListOfSweets() {
            // Given
            Sweet sweet2 = Sweet.builder()
                    .id(2L)
                    .name("Gummy Bears")
                    .category("Candy")
                    .price(new BigDecimal("2.99"))
                    .quantity(200)
                    .isAvailable(true)
                    .build();
            
            given(sweetRepository.findAll()).willReturn(Arrays.asList(testSweet, sweet2));

            // When
            List<SweetResponse> result = sweetService.getAllSweets();

            // Then
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getName()).isEqualTo(testSweet.getName());
            assertThat(result.get(1).getName()).isEqualTo(sweet2.getName());
        }

        @Test
        @DisplayName("Should return empty list when no sweets exist")
        void getAllSweets_WhenNoSweets_ShouldReturnEmptyList() {
            // Given
            given(sweetRepository.findAll()).willReturn(List.of());

            // When
            List<SweetResponse> result = sweetService.getAllSweets();

            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return sweet by ID when exists")
        void getSweetById_WhenExists_ShouldReturnSweet() {
            // Given
            given(sweetRepository.findById(1L)).willReturn(Optional.of(testSweet));

            // When
            SweetResponse result = sweetService.getSweetById(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(testSweet.getId());
            assertThat(result.getName()).isEqualTo(testSweet.getName());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when sweet doesn't exist")
        void getSweetById_WhenNotExists_ShouldThrowException() {
            // Given
            given(sweetRepository.findById(999L)).willReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> sweetService.getSweetById(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Sweet")
                    .hasMessageContaining("999");
        }
    }

    @Nested
    @DisplayName("Search Sweet Tests")
    class SearchSweetTests {

        @Test
        @DisplayName("Should search sweets by name")
        void searchByName_ShouldReturnMatchingSweets() {
            // Given
            given(sweetRepository.findByNameContainingIgnoreCase("Chocolate"))
                    .willReturn(List.of(testSweet));

            // When
            List<SweetResponse> result = sweetService.searchByName("Chocolate");

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getName()).containsIgnoringCase("Chocolate");
        }

        @Test
        @DisplayName("Should search sweets by category")
        void searchByCategory_ShouldReturnMatchingSweets() {
            // Given
            given(sweetRepository.findByCategoryContainingIgnoreCase("Chocolate"))
                    .willReturn(List.of(testSweet));

            // When
            List<SweetResponse> result = sweetService.searchByCategory("Chocolate");

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getCategory()).isEqualTo("Chocolate");
        }

        @Test
        @DisplayName("Should search sweets by price range")
        void searchByPriceRange_ShouldReturnMatchingSweets() {
            // Given
            BigDecimal minPrice = new BigDecimal("5.00");
            BigDecimal maxPrice = new BigDecimal("10.00");
            given(sweetRepository.findByPriceBetween(minPrice, maxPrice))
                    .willReturn(List.of(testSweet));

            // When
            List<SweetResponse> result = sweetService.searchByPriceRange(minPrice, maxPrice);

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getPrice())
                    .isGreaterThanOrEqualTo(minPrice)
                    .isLessThanOrEqualTo(maxPrice);
        }
    }

    @Nested
    @DisplayName("Update Sweet Tests")
    class UpdateSweetTests {

        @Test
        @DisplayName("Should update sweet successfully")
        void updateSweet_WhenExists_ShouldReturnUpdatedSweet() {
            // Given
            Sweet updatedSweet = Sweet.builder()
                    .id(1L)
                    .name("Updated Truffle")
                    .category("Chocolate")
                    .price(new BigDecimal("6.99"))
                    .quantity(100)
                    .isAvailable(true)
                    .build();

            given(sweetRepository.findById(1L)).willReturn(Optional.of(testSweet));
            given(sweetRepository.existsByNameIgnoreCase("Updated Truffle")).willReturn(false);
            given(sweetRepository.save(any(Sweet.class))).willReturn(updatedSweet);

            // When
            SweetResponse result = sweetService.updateSweet(1L, updateRequest);

            // Then
            assertThat(result.getName()).isEqualTo("Updated Truffle");
            assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("6.99"));
        }

        @Test
        @DisplayName("Should throw exception when updating non-existent sweet")
        void updateSweet_WhenNotExists_ShouldThrowException() {
            // Given
            given(sweetRepository.findById(999L)).willReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> sweetService.updateSweet(999L, updateRequest))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Delete Sweet Tests")
    class DeleteSweetTests {

        @Test
        @DisplayName("Should delete sweet successfully")
        void deleteSweet_WhenExists_ShouldDeleteSuccessfully() {
            // Given
            given(sweetRepository.findById(1L)).willReturn(Optional.of(testSweet));
            willDoNothing().given(sweetRepository).delete(testSweet);

            // When
            sweetService.deleteSweet(1L);

            // Then
            then(sweetRepository).should().delete(testSweet);
        }

        @Test
        @DisplayName("Should throw exception when deleting non-existent sweet")
        void deleteSweet_WhenNotExists_ShouldThrowException() {
            // Given
            given(sweetRepository.findById(999L)).willReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> sweetService.deleteSweet(999L))
                    .isInstanceOf(ResourceNotFoundException.class);

            then(sweetRepository).should(never()).delete(any(Sweet.class));
        }
    }

    @Nested
    @DisplayName("Restock Sweet Tests")
    class RestockSweetTests {

        @Test
        @DisplayName("Should restock sweet successfully")
        void restockSweet_ShouldIncreaseQuantity() {
            // Given
            int restockAmount = 50;
            Sweet restockedSweet = Sweet.builder()
                    .id(1L)
                    .name("Chocolate Truffle")
                    .category("Chocolate")
                    .price(new BigDecimal("5.99"))
                    .quantity(150) // 100 + 50
                    .isAvailable(true)
                    .build();

            given(sweetRepository.findById(1L)).willReturn(Optional.of(testSweet));
            given(sweetRepository.save(any(Sweet.class))).willReturn(restockedSweet);

            // When
            SweetResponse result = sweetService.restockSweet(1L, restockAmount);

            // Then
            assertThat(result.getQuantity()).isEqualTo(150);
        }

        @Test
        @DisplayName("Should throw exception for invalid restock amount")
        void restockSweet_WithInvalidAmount_ShouldThrowException() {
            // Given
            given(sweetRepository.findById(1L)).willReturn(Optional.of(testSweet));

            // When/Then
            assertThatThrownBy(() -> sweetService.restockSweet(1L, -10))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("positive");
        }
    }
}
