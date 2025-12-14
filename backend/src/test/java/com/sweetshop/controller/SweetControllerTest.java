package com.sweetshop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sweetshop.dto.SweetCreateRequest;
import com.sweetshop.dto.SweetResponse;
import com.sweetshop.entity.Role;
import com.sweetshop.entity.User;
import com.sweetshop.security.JwtService;
import com.sweetshop.service.SweetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration Tests for SweetController
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SweetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private SweetService sweetService;

    @MockBean
    private UserDetailsService userDetailsService;

    private String userToken;
    private String adminToken;
    private SweetResponse sweetResponse;
    private User regularUser;
    private User adminUser;

    @BeforeEach
    void setUp() {
        // Create test users
        regularUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encoded")
                .fullName("Test User")
                .role(Role.USER)
                .isActive(true)
                .build();

        adminUser = User.builder()
                .id(2L)
                .username("admin")
                .email("admin@example.com")
                .password("encoded")
                .fullName("Admin User")
                .role(Role.ADMIN)
                .isActive(true)
                .build();

        // Generate tokens
        userToken = jwtService.generateToken(regularUser);
        adminToken = jwtService.generateToken(adminUser);

        // Mock UserDetailsService
        given(userDetailsService.loadUserByUsername("testuser")).willReturn(regularUser);
        given(userDetailsService.loadUserByUsername("admin")).willReturn(adminUser);

        // Setup test response
        sweetResponse = SweetResponse.builder()
                .id(1L)
                .name("Chocolate Truffle")
                .category("Chocolate")
                .price(new BigDecimal("5.99"))
                .quantity(100)
                .description("Delicious truffle")
                .isAvailable(true)
                .canPurchase(true)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("GET /api/sweets Tests")
    class GetSweetsTests {

        @Test
        @DisplayName("Should return all sweets for authenticated user")
        void getAllSweets_WithAuth_ShouldReturnOk() throws Exception {
            // Given
            given(sweetService.getAllSweets()).willReturn(List.of(sweetResponse));

            // When/Then
            mockMvc.perform(get("/api/sweets")
                            .header("Authorization", "Bearer " + userToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data[0].name").value("Chocolate Truffle"));
        }

        @Test
        @DisplayName("Should return 401 for unauthenticated request")
        void getAllSweets_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
            mockMvc.perform(get("/api/sweets"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Should return sweet by ID")
        void getSweetById_ShouldReturnSweet() throws Exception {
            // Given
            given(sweetService.getSweetById(1L)).willReturn(sweetResponse);

            // When/Then
            mockMvc.perform(get("/api/sweets/1")
                            .header("Authorization", "Bearer " + userToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.name").value("Chocolate Truffle"));
        }
    }

    @Nested
    @DisplayName("POST /api/sweets Tests (Admin Only)")
    class CreateSweetTests {

        @Test
        @DisplayName("Should create sweet when admin")
        void createSweet_AsAdmin_ShouldReturnCreated() throws Exception {
            // Given
            SweetCreateRequest createRequest = SweetCreateRequest.builder()
                    .name("New Sweet")
                    .category("Candy")
                    .price(new BigDecimal("3.99"))
                    .quantity(50)
                    .description("A new sweet")
                    .build();

            given(sweetService.createSweet(any(SweetCreateRequest.class))).willReturn(sweetResponse);

            // When/Then
            mockMvc.perform(post("/api/sweets")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @DisplayName("Should return 403 when regular user tries to create sweet")
        void createSweet_AsUser_ShouldReturnForbidden() throws Exception {
            // Given
            SweetCreateRequest createRequest = SweetCreateRequest.builder()
                    .name("New Sweet")
                    .category("Candy")
                    .price(new BigDecimal("3.99"))
                    .quantity(50)
                    .build();

            // When/Then
            mockMvc.perform(post("/api/sweets")
                            .header("Authorization", "Bearer " + userToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createRequest)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("Search Tests")
    class SearchTests {

        @Test
        @DisplayName("Should search sweets by name")
        void searchSweets_ByName_ShouldReturnResults() throws Exception {
            // Given
            given(sweetService.searchSweets("Chocolate", null, null, null))
                    .willReturn(List.of(sweetResponse));

            // When/Then
            mockMvc.perform(get("/api/sweets/search")
                            .param("name", "Chocolate")
                            .header("Authorization", "Bearer " + userToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").isArray());
        }

        @Test
        @DisplayName("Should search sweets by price range")
        void searchSweets_ByPriceRange_ShouldReturnResults() throws Exception {
            // Given
            given(sweetService.searchSweets(null, null, new BigDecimal("1.00"), new BigDecimal("10.00")))
                    .willReturn(List.of(sweetResponse));

            // When/Then
            mockMvc.perform(get("/api/sweets/search")
                            .param("minPrice", "1.00")
                            .param("maxPrice", "10.00")
                            .header("Authorization", "Bearer " + userToken))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("DELETE /api/sweets/{id} Tests")
    class DeleteSweetTests {

        @Test
        @DisplayName("Should delete sweet when admin")
        void deleteSweet_AsAdmin_ShouldReturnOk() throws Exception {
            // When/Then
            mockMvc.perform(delete("/api/sweets/1")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @DisplayName("Should return 403 when regular user tries to delete")
        void deleteSweet_AsUser_ShouldReturnForbidden() throws Exception {
            mockMvc.perform(delete("/api/sweets/1")
                            .header("Authorization", "Bearer " + userToken))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("Categories Tests")
    class CategoriesTests {

        @Test
        @DisplayName("Should return all categories")
        void getAllCategories_ShouldReturnList() throws Exception {
            // Given
            given(sweetService.getAllCategories())
                    .willReturn(Arrays.asList("Chocolate", "Candy", "Traditional", "Premium"));

            // When/Then
            mockMvc.perform(get("/api/categories")
                            .header("Authorization", "Bearer " + userToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data.length()").value(4));
        }
    }
}
