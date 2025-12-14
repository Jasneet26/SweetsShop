package com.sweetshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Application Entry Point for Sweet Shop Management System
 * 
 * Architecture: Clean layered architecture following SOLID principles
 * - Controller Layer: REST API endpoints
 * - Service Layer: Business logic
 * - Repository Layer: Data access
 * - Security Layer: JWT-based authentication & authorization
 */
@SpringBootApplication
public class SweetShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(SweetShopApplication.class, args);
    }
}
