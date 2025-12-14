package com.sweetshop.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when there's insufficient stock for a purchase.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(String sweetName, int requested, int available) {
        super(String.format("Insufficient stock for '%s'. Requested: %d, Available: %d", 
                sweetName, requested, available));
    }
}
