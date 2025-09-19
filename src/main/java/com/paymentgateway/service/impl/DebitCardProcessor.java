package com.paymentgateway.service.impl;

import com.paymentgateway.model.*;
import com.paymentgateway.service.PaymentProcessor;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Debit card payment processor implementation
 */
@Service
public class DebitCardProcessor implements PaymentProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(DebitCardProcessor.class);
    
    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.info("Processing debit card payment for transaction: {}", request.getTransactionId());
        
        try {
            // Validate payment details
            if (!validatePayment(request)) {
                return createFailureResponse(request, "Invalid payment details", "DC_INVALID_DETAILS");
            }
            
            DebitCardDetails cardDetails = (DebitCardDetails) request.getPaymentDetails();
            
            // Simulate payment processing
            boolean isProcessed = simulatePaymentProcessing(cardDetails, request);
            
            if (isProcessed) {
                PaymentResponse response = createSuccessResponse(request);
                logger.info("Debit card payment successful for transaction: {}", request.getTransactionId());
                return response;
            } else {
                return createFailureResponse(request, "Insufficient funds or payment declined", "DC_DECLINED");
            }
            
        } catch (Exception e) {
            logger.error("Error processing debit card payment: {}", e.getMessage(), e);
            return createFailureResponse(request, "Payment processing error", "DC_PROCESSING_ERROR");
        }
    }
    
    @Override
    public boolean validatePayment(PaymentRequest request) {
        if (request.getPaymentDetails() == null || 
            !(request.getPaymentDetails() instanceof DebitCardDetails)) {
            return false;
        }
        
        DebitCardDetails cardDetails = (DebitCardDetails) request.getPaymentDetails();
        
        // Validate card details
        if (!cardDetails.isValid()) {
            return false;
        }
        
        // Additional validations
        return isCardNotExpired(cardDetails) && 
               isValidCardNumber(cardDetails.getCardNumber()) &&
               request.getAmount() != null && 
               request.getAmount().compareTo(java.math.BigDecimal.ZERO) > 0;
    }
    
    @Override
    public PaymentMethod getSupportedPaymentMethod() {
        return PaymentMethod.DEBIT_CARD;
    }
    
    private boolean simulatePaymentProcessing(DebitCardDetails cardDetails, PaymentRequest request) {
        // Simulate different scenarios based on card number and amount
        String cardNumber = cardDetails.getCardNumber();
        
        // Test card numbers for different scenarios
        if (cardNumber.endsWith("0000")) {
            return false; // Declined
        } else if (cardNumber.endsWith("2222")) {
            // Insufficient funds simulation
            return request.getAmount().compareTo(new java.math.BigDecimal("1000")) <= 0;
        } else if (cardNumber.endsWith("1111")) {
            // Simulate processing delay for debit cards (PIN verification)
            try {
                Thread.sleep(1500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        return true; // Success
    }
    
    private boolean isCardNotExpired(DebitCardDetails cardDetails) {
        try {
            int expiryMonth = Integer.parseInt(cardDetails.getExpiryMonth());
            int expiryYear = Integer.parseInt(cardDetails.getExpiryYear());
            
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expiryDate = LocalDateTime.of(expiryYear, expiryMonth, 1, 0, 0);
            
            return expiryDate.isAfter(now);
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private boolean isValidCardNumber(String cardNumber) {
        // Simple Luhn algorithm implementation
        if (cardNumber == null || cardNumber.length() < 13 || cardNumber.length() > 19) {
            return false;
        }
        
        int sum = 0;
        boolean alternate = false;
        
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        return sum % 10 == 0;
    }
    
    private PaymentResponse createSuccessResponse(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();
        response.setTransactionId(request.getTransactionId());
        response.setPaymentId(generatePaymentId());
        response.setStatus(PaymentStatus.SUCCESS);
        response.setAmount(request.getAmount());
        response.setCurrency(request.getCurrency());
        response.setPaymentMethod(PaymentMethod.DEBIT_CARD);
        response.setMessage("Payment processed successfully");
        
        Map<String, String> additionalInfo = new HashMap<>();
        DebitCardDetails cardDetails = (DebitCardDetails) request.getPaymentDetails();
        additionalInfo.put("maskedCardNumber", cardDetails.getMaskedCardNumber());
        additionalInfo.put("cardHolderName", cardDetails.getCardHolderName());
        if (cardDetails.getBankName() != null) {
            additionalInfo.put("bankName", cardDetails.getBankName());
        }
        response.setAdditionalInfo(additionalInfo);
        
        return response;
    }
    
    private PaymentResponse createFailureResponse(PaymentRequest request, String message, String errorCode) {
        PaymentResponse response = new PaymentResponse();
        response.setTransactionId(request.getTransactionId());
        response.setStatus(PaymentStatus.FAILED);
        response.setAmount(request.getAmount());
        response.setCurrency(request.getCurrency());
        response.setPaymentMethod(PaymentMethod.DEBIT_CARD);
        response.setMessage(message);
        response.setErrorCode(errorCode);
        
        return response;
    }
    
    private String generatePaymentId() {
        return "DC_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
} 