package com.sweetshop.config;

import com.sweetshop.entity.Role;
import com.sweetshop.entity.Sweet;
import com.sweetshop.entity.User;
import com.sweetshop.repository.SweetRepository;
import com.sweetshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Data Initializer - Seeds the database with initial data.
 * Only runs if the database is empty.
 * 
 * Profiles:
 * - Default: Runs on startup
 * - "test": Skipped in test environment
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SweetRepository sweetRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initializeUsers();
        initializeSweets();
    }

    private void initializeUsers() {
        if (userRepository.count() == 0) {
            log.info("Initializing default users...");

            // Create admin user
            User admin = User.builder()
                    .username("admin")
                    .email("admin@sweetshop.com")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("System Administrator")
                    .role(Role.ADMIN)
                    .isActive(true)
                    .build();

            // Create demo user
            User demoUser = User.builder()
                    .username("demo")
                    .email("demo@sweetshop.com")
                    .password(passwordEncoder.encode("demo123"))
                    .fullName("Demo User")
                    .role(Role.USER)
                    .isActive(true)
                    .build();

            userRepository.saveAll(Arrays.asList(admin, demoUser));
            log.info("Created default admin (admin/admin123) and demo user (demo/demo123)");
        }
    }

    private void initializeSweets() {
        if (sweetRepository.count() == 0) {
            log.info("Initializing sample sweets...");

            List<Sweet> sweets = Arrays.asList(
                    // Chocolates
                    Sweet.builder()
                            .name("Dark Chocolate Truffle")
                            .category("Chocolate")
                            .price(new BigDecimal("299.00"))
                            .quantity(100)
                            .description("Rich and creamy dark chocolate truffle with a smooth ganache center")
                            .imageUrl("https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Milk Chocolate Bar")
                            .category("Chocolate")
                            .price(new BigDecimal("149.00"))
                            .quantity(150)
                            .description("Classic milk chocolate bar made with premium cocoa")
                            .imageUrl("https://images.unsplash.com/photo-1606312619070-d48b4c652a52?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("White Chocolate Hearts")
                            .category("Chocolate")
                            .price(new BigDecimal("249.00"))
                            .quantity(80)
                            .description("Delicate white chocolate hearts perfect for gifting")
                            .imageUrl("https://images.unsplash.com/photo-1582176604856-e824b4736522?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Hazelnut Praline")
                            .category("Chocolate")
                            .price(new BigDecimal("349.00"))
                            .quantity(60)
                            .description("Crunchy hazelnut praline coated in Belgian chocolate")
                            .imageUrl("https://images.unsplash.com/photo-1511381939415-e44015466834?w=400")
                            .isAvailable(true)
                            .build(),

                    // Indian Traditional Sweets
                    Sweet.builder()
                            .name("Kaju Katli")
                            .category("Traditional")
                            .price(new BigDecimal("450.00"))
                            .quantity(100)
                            .description("Premium cashew fudge with silver leaf coating - a royal Indian delicacy")
                            .imageUrl("https://images.unsplash.com/photo-1666190095767-53d193ca5a91?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Gulab Jamun")
                            .category("Traditional")
                            .price(new BigDecimal("180.00"))
                            .quantity(200)
                            .description("Soft milk dumplings soaked in rose-flavored sugar syrup")
                            .imageUrl("https://images.unsplash.com/photo-1666190095748-a9c2873b69f1?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Rasgulla")
                            .category("Traditional")
                            .price(new BigDecimal("160.00"))
                            .quantity(180)
                            .description("Soft and spongy cottage cheese balls in light sugar syrup")
                            .imageUrl("https://images.unsplash.com/photo-1601303516367-71bbc727aa8c?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Jalebi")
                            .category("Traditional")
                            .price(new BigDecimal("120.00"))
                            .quantity(250)
                            .description("Crispy deep-fried spirals soaked in saffron sugar syrup")
                            .imageUrl("https://images.unsplash.com/photo-1589119908995-c6837fa14848?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Laddu (Besan)")
                            .category("Traditional")
                            .price(new BigDecimal("220.00"))
                            .quantity(150)
                            .description("Traditional gram flour balls with cardamom and dry fruits")
                            .imageUrl("https://images.unsplash.com/photo-1598301257982-0cf014dabbcd?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Barfi Assortment")
                            .category("Traditional")
                            .price(new BigDecimal("280.00"))
                            .quantity(100)
                            .description("Assorted milk-based fudge with pistachio, almond, and rose flavors")
                            .imageUrl("https://images.unsplash.com/photo-1590080876351-941da357a7a3?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Mysore Pak")
                            .category("Traditional")
                            .price(new BigDecimal("320.00"))
                            .quantity(80)
                            .description("Melt-in-mouth ghee-based sweet from Karnataka")
                            .imageUrl("https://images.unsplash.com/photo-1519676867240-f03562e64548?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Peda")
                            .category("Traditional")
                            .price(new BigDecimal("200.00"))
                            .quantity(120)
                            .description("Soft milk-based sweet flavored with cardamom and saffron")
                            .imageUrl("https://images.unsplash.com/photo-1548741487-18d363dc4469?w=400")
                            .isAvailable(true)
                            .build(),

                    // Candy
                    Sweet.builder()
                            .name("Rainbow Gummy Bears")
                            .category("Candy")
                            .price(new BigDecimal("99.00"))
                            .quantity(200)
                            .description("Colorful fruit-flavored gummy bears in assorted flavors")
                            .imageUrl("https://images.unsplash.com/photo-1582058091505-f87a2e55a40f?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Sour Patch Kids")
                            .category("Candy")
                            .price(new BigDecimal("89.00"))
                            .quantity(180)
                            .description("First they're sour, then they're sweet!")
                            .imageUrl("https://images.unsplash.com/photo-1575224300306-1b8da36134ec?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Lollipop Assortment")
                            .category("Candy")
                            .price(new BigDecimal("49.00"))
                            .quantity(250)
                            .description("Classic lollipops in cherry, grape, and orange flavors")
                            .imageUrl("https://images.unsplash.com/photo-1587049352847-f1920a92a82c?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Jelly Beans Mix")
                            .category("Candy")
                            .price(new BigDecimal("129.00"))
                            .quantity(120)
                            .description("40 flavors of premium jelly beans")
                            .imageUrl("https://images.unsplash.com/photo-1600359756098-8bc52195bbaf?w=400")
                            .isAvailable(true)
                            .build(),

                    // Premium
                    Sweet.builder()
                            .name("Artisan Caramels")
                            .category("Premium")
                            .price(new BigDecimal("399.00"))
                            .quantity(50)
                            .description("Hand-crafted sea salt caramels in a gift box")
                            .imageUrl("https://images.unsplash.com/photo-1548741487-18d363dc4469?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("French Macarons Box")
                            .category("Premium")
                            .price(new BigDecimal("549.00"))
                            .quantity(40)
                            .description("Assorted French macarons - 6 pieces per box")
                            .imageUrl("https://images.unsplash.com/photo-1558326567-98ae2405596b?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Turkish Delight")
                            .category("Premium")
                            .price(new BigDecimal("349.00"))
                            .quantity(60)
                            .description("Rose-flavored Turkish delight dusted with powdered sugar")
                            .imageUrl("https://images.unsplash.com/photo-1590080876351-941da357a7a3?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Belgian Praline Collection")
                            .category("Premium")
                            .price(new BigDecimal("699.00"))
                            .quantity(30)
                            .description("Luxury assortment of 12 Belgian chocolate pralines")
                            .imageUrl("https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400")
                            .isAvailable(true)
                            .build(),
                    Sweet.builder()
                            .name("Dry Fruit Mithai Box")
                            .category("Premium")
                            .price(new BigDecimal("799.00"))
                            .quantity(40)
                            .description("Premium dry fruit sweets with almonds, pistachios, and cashews")
                            .imageUrl("https://images.unsplash.com/photo-1548741487-18d363dc4469?w=400")
                            .isAvailable(true)
                            .build(),

                    // Out of stock (for testing)
                    Sweet.builder()
                            .name("Limited Edition Truffles")
                            .category("Premium")
                            .price(new BigDecimal("899.00"))
                            .quantity(0)
                            .description("Seasonal limited edition truffles - Currently out of stock")
                            .imageUrl("https://images.unsplash.com/photo-1511381939415-e44015466834?w=400")
                            .isAvailable(true)
                            .build()
            );

            sweetRepository.saveAll(sweets);
            log.info("Created {} sample sweets", sweets.size());
        }
    }
}
