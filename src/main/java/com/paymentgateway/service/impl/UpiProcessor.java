package com.paymentgateway.service.impl;

import com.paymentgateway.model.*;
import com.paymentgateway.service.PaymentProcessor;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Arrays;
import java.util.List;

/**
 * UPI payment processor implementation
 */
@Service
public class UpiProcessor implements PaymentProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(UpiProcessor.class);
    
    // Supported UPI providers
    private static final List<String> SUPPORTED_UPI_PROVIDERS = Arrays.asList(
        "paytm", "phonepe", "googlepay", "amazonpay", "bhim", "ybl", "okhdfcbank", "okaxis", "okicici", "oksbi"
    );
    
    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.info("Processing UPI payment for transaction: {}", request.getTransactionId());
        
        try {
            // Validate payment details
            if (!validatePayment(request)) {
                return createFailureResponse(request, "Invalid payment details", "UPI_INVALID_DETAILS");
            }
            
            UpiDetails upiDetails = (UpiDetails) request.getPaymentDetails();
            
            // Check if UPI provider is supported
            if (!isUpiProviderSupported(upiDetails.getUpiId())) {
                return createFailureResponse(request, "UPI provider not supported", "UPI_PROVIDER_NOT_SUPPORTED");
            }
            
            // Simulate payment processing
            boolean isProcessed = simulatePaymentProcessing(upiDetails, request);
            
            if (isProcessed) {
                PaymentResponse response = createSuccessResponse(request);
                logger.info("UPI payment successful for transaction: {}", request.getTransactionId());
                return response;
            } else {
                return createFailureResponse(request, "UPI payment failed - User declined or insufficient funds", "UPI_DECLINED");
            }
            
        } catch (Exception e) {
            logger.error("Error processing UPI payment: {}", e.getMessage(), e);
            return createFailureResponse(request, "Payment processing error", "UPI_PROCESSING_ERROR");
        }
    }
    
    @Override
    public boolean validatePayment(PaymentRequest request) {
        if (request.getPaymentDetails() == null || 
            !(request.getPaymentDetails() instanceof UpiDetails)) {
            return false;
        }
        
        UpiDetails upiDetails = (UpiDetails) request.getPaymentDetails();
        
        // Validate UPI details
        if (!upiDetails.isValid()) {
            return false;
        }
        
        // Additional validations
        return request.getAmount() != null && 
               request.getAmount().compareTo(java.math.BigDecimal.ZERO) > 0 &&
               request.getAmount().compareTo(new java.math.BigDecimal("100000")) <= 0 && // UPI limit
               isUpiProviderSupported(upiDetails.getUpiId());
    }
    
    @Override
    public PaymentMethod getSupportedPaymentMethod() {
        return PaymentMethod.UPI;
    }
    
    private boolean isUpiProviderSupported(String upiId) {
        if (upiId == null || !upiId.contains("@")) {
            return false;
        }
        
        String provider = upiId.substring(upiId.lastIndexOf("@") + 1).toLowerCase();
        return SUPPORTED_UPI_PROVIDERS.contains(provider);
    }
    
    private boolean simulatePaymentProcessing(UpiDetails upiDetails, PaymentRequest request) {
        // Simulate different scenarios based on UPI ID and amount
        String upiId = upiDetails.getUpiId();
        
        // Test UPI IDs for different scenarios
        if (upiId.contains("test0000")) {
            return false; // User declined
        } else if (upiId.contains("test1111")) {
            return false; // Insufficient funds
        } else if (upiId.contains("test2222")) {
            // Simulate UPI timeout
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return false; // Timeout
        }
        
        // UPI payments are generally fast
        try {
            Thread.sleep(500); // Quick processing
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Simulate 95% success rate for UPI
        return Math.random() > 0.05;
    }
    
    private PaymentResponse createSuccessResponse(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();
        response.setTransactionId(request.getTransactionId());
        response.setPaymentId(generatePaymentId());
        response.setStatus(PaymentStatus.SUCCESS);
        response.setAmount(request.getAmount());
        response.setCurrency(request.getCurrency());
        response.setPaymentMethod(PaymentMethod.UPI);
        response.setMessage("Payment processed successfully");
        
        Map<String, String> additionalInfo = new HashMap<>();
        UpiDetails upiDetails = (UpiDetails) request.getPaymentDetails();
        additionalInfo.put("maskedUpiId", upiDetails.getMaskedUpiId());
        if (upiDetails.getPayerName() != null) {
            additionalInfo.put("payerName", upiDetails.getPayerName());
        }
        if (upiDetails.getAppName() != null) {
            additionalInfo.put("appName", upiDetails.getAppName());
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
        response.setPaymentMethod(PaymentMethod.UPI);
        response.setMessage(message);
        response.setErrorCode(errorCode);
        
        return response;
    }
    
    private String generatePaymentId() {
        return "UPI_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
} 