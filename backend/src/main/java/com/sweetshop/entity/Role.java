package com.sweetshop.entity;

/**
 * Enum representing user roles in the system.
 * Used for role-based access control (RBAC).
 */
public enum Role {
    USER,   // Regular customer - can view and purchase sweets
    ADMIN   // Administrator - can manage sweets and inventory
}
