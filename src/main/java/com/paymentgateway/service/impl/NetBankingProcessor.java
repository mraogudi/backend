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
 * Net banking payment processor implementation
 */
@Service
public class NetBankingProcessor implements PaymentProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(NetBankingProcessor.class);
    
    // Supported banks list (simplified)
    private static final List<String> SUPPORTED_BANKS = Arrays.asList(
        "SBI", "HDFC", "ICICI", "AXIS", "PNB", "BOB", "CANARA", "UNION", "IOB", "KOTAK"
    );
    
    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.info("Processing net banking payment for transaction: {}", request.getTransactionId());
        
        try {
            // Validate payment details
            if (!validatePayment(request)) {
                return createFailureResponse(request, "Invalid payment details", "NB_INVALID_DETAILS");
            }
            
            NetBankingDetails bankingDetails = (NetBankingDetails) request.getPaymentDetails();
            
            // Check if bank is supported
            if (!isBankSupported(bankingDetails.getBankCode())) {
                return createFailureResponse(request, "Bank not supported", "NB_BANK_NOT_SUPPORTED");
            }
            
            // Simulate payment processing
            boolean isProcessed = simulatePaymentProcessing(bankingDetails, request);
            
            if (isProcessed) {
                PaymentResponse response = createSuccessResponse(request);
                logger.info("Net banking payment successful for transaction: {}", request.getTransactionId());
                return response;
            } else {
                return createFailureResponse(request, "Payment failed - Bank server unavailable", "NB_BANK_ERROR");
            }
            
        } catch (Exception e) {
            logger.error("Error processing net banking payment: {}", e.getMessage(), e);
            return createFailureResponse(request, "Payment processing error", "NB_PROCESSING_ERROR");
        }
    }
    
    @Override
    public boolean validatePayment(PaymentRequest request) {
        if (request.getPaymentDetails() == null || 
            !(request.getPaymentDetails() instanceof NetBankingDetails)) {
            return false;
        }
        
        NetBankingDetails bankingDetails = (NetBankingDetails) request.getPaymentDetails();
        
        // Validate banking details
        if (!bankingDetails.isValid()) {
            return false;
        }
        
        // Additional validations
        return request.getAmount() != null && 
               request.getAmount().compareTo(java.math.BigDecimal.ZERO) > 0 &&
               isBankSupported(bankingDetails.getBankCode());
    }
    
    @Override
    public PaymentMethod getSupportedPaymentMethod() {
        return PaymentMethod.NET_BANKING;
    }
    
    private boolean isBankSupported(String bankCode) {
        return SUPPORTED_BANKS.contains(bankCode.toUpperCase());
    }
    
    private boolean simulatePaymentProcessing(NetBankingDetails bankingDetails, PaymentRequest request) {
        // Simulate different scenarios based on bank code and account number
        String bankCode = bankingDetails.getBankCode();
        String accountNumber = bankingDetails.getAccountNumber();
        
        // Simulate bank-specific scenarios
        if ("HDFC".equalsIgnoreCase(bankCode) && accountNumber.endsWith("0000")) {
            return false; // Account blocked
        } else if ("SBI".equalsIgnoreCase(bankCode) && accountNumber.endsWith("1111")) {
            return false; // Insufficient funds
        } else if ("ICICI".equalsIgnoreCase(bankCode)) {
            // Simulate longer processing time for ICICI
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        // Simulate random failures (5% failure rate)
        return Math.random() > 0.05;
    }
    
    private PaymentResponse createSuccessResponse(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();
        response.setTransactionId(request.getTransactionId());
        response.setPaymentId(generatePaymentId());
        response.setStatus(PaymentStatus.SUCCESS);
        response.setAmount(request.getAmount());
        response.setCurrency(request.getCurrency());
        response.setPaymentMethod(PaymentMethod.NET_BANKING);
        response.setMessage("Payment processed successfully");
        
        Map<String, String> additionalInfo = new HashMap<>();
        NetBankingDetails bankingDetails = (NetBankingDetails) request.getPaymentDetails();
        additionalInfo.put("bankName", bankingDetails.getBankName());
        additionalInfo.put("maskedAccountNumber", bankingDetails.getMaskedAccountNumber());
        additionalInfo.put("accountHolderName", bankingDetails.getAccountHolderName());
        additionalInfo.put("ifscCode", bankingDetails.getIfscCode());
        response.setAdditionalInfo(additionalInfo);
        
        return response;
    }
    
    private PaymentResponse createFailureResponse(PaymentRequest request, String message, String errorCode) {
        PaymentResponse response = new PaymentResponse();
        response.setTransactionId(request.getTransactionId());
        response.setStatus(PaymentStatus.FAILED);
        response.setAmount(request.getAmount());
        response.setCurrency(request.getCurrency());
        response.setPaymentMethod(PaymentMethod.NET_BANKING);
        response.setMessage(message);
        response.setErrorCode(errorCode);
        
        return response;
    }
    
    private String generatePaymentId() {
        return "NB_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
} 