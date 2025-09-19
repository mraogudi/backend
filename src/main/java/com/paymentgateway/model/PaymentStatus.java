package com.paymentgateway.model;

/**
 * Enumeration of payment processing statuses
 */
public enum PaymentStatus {
    SUCCESS("Payment processed successfully"),
    FAILED("Payment processing failed"),
    PENDING("Payment is being processed"),
    CANCELLED("Payment was cancelled"),
    REFUNDED("Payment was refunded"),
    DECLINED("Payment was declined");
    
    private final String description;
    
    PaymentStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
} 