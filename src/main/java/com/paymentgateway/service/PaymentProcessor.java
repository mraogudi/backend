package com.paymentgateway.service;

import com.paymentgateway.model.PaymentRequest;
import com.paymentgateway.model.PaymentResponse;
import com.paymentgateway.model.PaymentMethod;

/**
 * Interface for payment processing implementations
 */
public interface PaymentProcessor {
    
    /**
     * Process a payment request
     * @param request the payment request to process
     * @return payment response with status and details
     */
    PaymentResponse processPayment(PaymentRequest request);
    
    /**
     * Validate payment details before processing
     * @param request the payment request to validate
     * @return true if valid, false otherwise
     */
    boolean validatePayment(PaymentRequest request);
    
    /**
     * Get supported payment method
     * @return the payment method this processor supports
     */
    PaymentMethod getSupportedPaymentMethod();
    
    /**
     * Check if payment method is supported
     * @param paymentMethod the payment method to check
     * @return true if supported, false otherwise
     */
    default boolean supports(PaymentMethod paymentMethod) {
        return getSupportedPaymentMethod().equals(paymentMethod);
    }
} 