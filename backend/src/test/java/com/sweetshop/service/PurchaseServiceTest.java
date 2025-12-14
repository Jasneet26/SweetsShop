package com.sweetshop.service;

import com.sweetshop.dto.PurchaseRequest;
import com.sweetshop.dto.PurchaseResponse;
import com.sweetshop.entity.Purchase;
import com.sweetshop.entity.Role;
import com.sweetshop.entity.Sweet;
import com.sweetshop.entity.User;
import com.sweetshop.exception.InsufficientStockException;
import com.sweetshop.repository.PurchaseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

/**
 * Unit Tests for PurchaseService
 */
@ExtendWith(MockitoExtension.class)
class PurchaseServiceTest {

    @Mock
    private PurchaseRepository purchaseRepository;

    @Mock
    private SweetService sweetService;

    @Mock
    private AuthService authService;

    @InjectMocks
    private PurchaseService purchaseService;

    private User testUser;
    private Sweet testSweet;
    private Purchase testPurchase;
    private PurchaseRequest purchaseRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .fullName("Test User")
                .role(Role.USER)
                .build();

        testSweet = Sweet.builder()
                .id(1L)
                .name("Chocolate Truffle")
                .category("Chocolate")
                .price(new BigDecimal("5.99"))
                .quantity(100)
                .isAvailable(true)
                .build();

        testPurchase = Purchase.builder()
                .id(1L)
                .user(testUser)
                .sweet(testSweet)
                .quantity(2)
                .unitPrice(new BigDecimal("5.99"))
                .totalPrice(new BigDecimal("11.98"))
                .purchasedAt(LocalDateTime.now())
                .build();

        purchaseRequest = PurchaseRequest.builder()
                .sweetId(1L)
                .quantity(2)
                .build();
    }

    @Nested
    @DisplayName("Purchase Sweet Tests")
    class PurchaseSweetTests {

        @Test
        @DisplayName("Should complete purchase successfully when stock is available")
        void purchaseSweet_WhenStockAvailable_ShouldReturnPurchaseResponse() {
            // Given
            given(authService.getUserById(1L)).willReturn(testUser);
            given(sweetService.findSweetById(1L)).willReturn(testSweet);
            given(sweetService.decreaseQuantity(1L, 2)).willReturn(testSweet);
            given(purchaseRepository.save(any(Purchase.class))).willReturn(testPurchase);

            // When
            PurchaseResponse result = purchaseService.purchaseSweet(1L, purchaseRequest);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getSweetId()).isEqualTo(testSweet.getId());
            assertThat(result.getQuantity()).isEqualTo(purchaseRequest.getQuantity());
            assertThat(result.getUnitPrice()).isEqualByComparingTo(testSweet.getPrice());
            
            then(sweetService).should().decreaseQuantity(1L, 2);
            then(purchaseRepository).should().save(any(Purchase.class));
        }

        @Test
        @DisplayName("Should throw exception when sweet is out of stock")
        void purchaseSweet_WhenOutOfStock_ShouldThrowException() {
            // Given
            Sweet outOfStockSweet = Sweet.builder()
                    .id(1L)
                    .name("Chocolate Truffle")
                    .quantity(0)
                    .isAvailable(true)
                    .build();

            given(authService.getUserById(1L)).willReturn(testUser);
            given(sweetService.findSweetById(1L)).willReturn(outOfStockSweet);

            // When/Then
            assertThatThrownBy(() -> purchaseService.purchaseSweet(1L, purchaseRequest))
                    .isInstanceOf(InsufficientStockException.class);

            then(purchaseRepository).should(never()).save(any(Purchase.class));
        }

        @Test
        @DisplayName("Should throw exception when requested quantity exceeds stock")
        void purchaseSweet_WhenInsufficientStock_ShouldThrowException() {
            // Given
            Sweet lowStockSweet = Sweet.builder()
                    .id(1L)
                    .name("Chocolate Truffle")
                    .quantity(1) // Only 1 available
                    .isAvailable(true)
                    .build();

            PurchaseRequest largeRequest = PurchaseRequest.builder()
                    .sweetId(1L)
                    .quantity(5) // Requesting 5
                    .build();

            given(authService.getUserById(1L)).willReturn(testUser);
            given(sweetService.findSweetById(1L)).willReturn(lowStockSweet);

            // When/Then
            assertThatThrownBy(() -> purchaseService.purchaseSweet(1L, largeRequest))
                    .isInstanceOf(InsufficientStockException.class)
                    .hasMessageContaining("Insufficient stock");
        }
    }

    @Nested
    @DisplayName("Purchase History Tests")
    class PurchaseHistoryTests {

        @Test
        @DisplayName("Should return user's purchase history")
        void getUserPurchaseHistory_ShouldReturnList() {
            // Given
            Purchase purchase2 = Purchase.builder()
                    .id(2L)
                    .user(testUser)
                    .sweet(testSweet)
                    .quantity(1)
                    .unitPrice(new BigDecimal("5.99"))
                    .totalPrice(new BigDecimal("5.99"))
                    .purchasedAt(LocalDateTime.now())
                    .build();

            given(purchaseRepository.findByUserIdOrderByPurchasedAtDesc(1L))
                    .willReturn(Arrays.asList(testPurchase, purchase2));

            // When
            List<PurchaseResponse> result = purchaseService.getUserPurchaseHistory(1L);

            // Then
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getId()).isEqualTo(testPurchase.getId());
        }

        @Test
        @DisplayName("Should return empty list when user has no purchases")
        void getUserPurchaseHistory_WhenNoPurchases_ShouldReturnEmptyList() {
            // Given
            given(purchaseRepository.findByUserIdOrderByPurchasedAtDesc(1L))
                    .willReturn(List.of());

            // When
            List<PurchaseResponse> result = purchaseService.getUserPurchaseHistory(1L);

            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return all purchases for admin")
        void getAllPurchases_ShouldReturnAllPurchases() {
            // Given
            given(purchaseRepository.findAll()).willReturn(List.of(testPurchase));

            // When
            List<PurchaseResponse> result = purchaseService.getAllPurchases();

            // Then
            assertThat(result).hasSize(1);
        }
    }
}
