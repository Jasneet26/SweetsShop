package com.sweetshop.repository;

import com.sweetshop.entity.Sweet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Repository Tests for SweetRepository
 * 
 * Uses @DataJpaTest for repository layer testing
 */
@DataJpaTest
@ActiveProfiles("test")
class SweetRepositoryTest {

    @Autowired
    private SweetRepository sweetRepository;

    private Sweet chocolate;
    private Sweet candy;
    private Sweet premium;

    @BeforeEach
    void setUp() {
        sweetRepository.deleteAll();

        chocolate = sweetRepository.save(Sweet.builder()
                .name("Dark Chocolate")
                .category("Chocolate")
                .price(new BigDecimal("5.99"))
                .quantity(100)
                .isAvailable(true)
                .build());

        candy = sweetRepository.save(Sweet.builder()
                .name("Gummy Bears")
                .category("Candy")
                .price(new BigDecimal("2.99"))
                .quantity(200)
                .isAvailable(true)
                .build());

        premium = sweetRepository.save(Sweet.builder()
                .name("Belgian Pralines")
                .category("Premium")
                .price(new BigDecimal("15.99"))
                .quantity(50)
                .isAvailable(true)
                .build());
    }

    @Test
    @DisplayName("Should find sweets by name containing (case-insensitive)")
    void findByNameContainingIgnoreCase_ShouldFindMatches() {
        // When
        List<Sweet> results = sweetRepository.findByNameContainingIgnoreCase("chocolate");

        // Then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Dark Chocolate");
    }

    @Test
    @DisplayName("Should find sweets by category")
    void findByCategoryIgnoreCase_ShouldFindMatches() {
        // When
        List<Sweet> results = sweetRepository.findByCategoryIgnoreCase("CANDY");

        // Then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Gummy Bears");
    }

    @Test
    @DisplayName("Should find sweets by price range")
    void findByPriceBetween_ShouldFindMatches() {
        // When
        List<Sweet> results = sweetRepository.findByPriceBetween(
                new BigDecimal("1.00"), 
                new BigDecimal("6.00")
        );

        // Then
        assertThat(results).hasSize(2);
        assertThat(results).extracting(Sweet::getName)
                .containsExactlyInAnyOrder("Dark Chocolate", "Gummy Bears");
    }

    @Test
    @DisplayName("Should find available sweets")
    void findByIsAvailableTrue_ShouldFindAvailableSweets() {
        // Given - make one unavailable
        chocolate.setAvailable(false);
        sweetRepository.save(chocolate);

        // When
        List<Sweet> results = sweetRepository.findByIsAvailableTrue();

        // Then
        assertThat(results).hasSize(2);
        assertThat(results).extracting(Sweet::getName)
                .doesNotContain("Dark Chocolate");
    }

    @Test
    @DisplayName("Should return all distinct categories")
    void findAllCategories_ShouldReturnUniqueCategories() {
        // When
        List<String> categories = sweetRepository.findAllCategories();

        // Then
        assertThat(categories).hasSize(3);
        assertThat(categories).containsExactlyInAnyOrder("Candy", "Chocolate", "Premium");
    }

    @Test
    @DisplayName("Should search with multiple criteria")
    void searchSweets_WithMultipleCriteria_ShouldFindMatches() {
        // When
        List<Sweet> results = sweetRepository.searchSweets(
                null,           // name
                "Chocolate",    // category
                null,           // minPrice
                null            // maxPrice
        );

        // Then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getCategory()).isEqualTo("Chocolate");
    }

    @Test
    @DisplayName("Should check if name exists")
    void existsByNameIgnoreCase_ShouldReturnTrueForExisting() {
        // When/Then
        assertThat(sweetRepository.existsByNameIgnoreCase("dark chocolate")).isTrue();
        assertThat(sweetRepository.existsByNameIgnoreCase("GUMMY BEARS")).isTrue();
        assertThat(sweetRepository.existsByNameIgnoreCase("NonExistent")).isFalse();
    }
}
