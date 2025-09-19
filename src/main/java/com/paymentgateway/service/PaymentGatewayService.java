package com.paymentgateway.service;

import com.paymentgateway.model.PaymentMethod;
import com.paymentgateway.model.PaymentRequest;
import com.paymentgateway.model.PaymentResponse;
import com.paymentgateway.model.PaymentStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Main payment gateway service that orchestrates payment processing
 */
@Service
public class PaymentGatewayService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentGatewayService.class);
    
    private final Map<PaymentMethod, PaymentProcessor> paymentProcessors;
    
    @Autowired
    public PaymentGatewayService(List<PaymentProcessor> processors) {
        this.paymentProcessors = processors.stream()
                .collect(Collectors.toMap(
                    PaymentProcessor::getSupportedPaymentMethod,
                    Function.identity()
                ));
        
        logger.info("Initialized payment gateway with {} processors: {}", 
                   paymentProcessors.size(), 
                   paymentProcessors.keySet());
    }
    
    /**
     * Process a payment request using the appropriate payment processor
     */
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.info("Processing payment request: {} with method: {}", 
                   request.getTransactionId(), request.getPaymentMethod());
        
        try {
            // Basic request validation
            if (!isValidRequest(request)) {
                return createValidationErrorResponse(request);
            }
            
            // Get the appropriate processor
            PaymentProcessor processor = getPaymentProcessor(request.getPaymentMethod());
            if (processor == null) {
                return createUnsupportedMethodResponse(request);
            }
            
            // Process the payment
            PaymentResponse response = processor.processPayment(request);
            
            logger.info("Payment processing completed for transaction: {} with status: {}", 
                       request.getTransactionId(), response.getStatus());
            
            return response;
            
        } catch (Exception e) {
            logger.error("Unexpected error processing payment for transaction: {}", 
                        request.getTransactionId(), e);
            return createErrorResponse(request, "Internal processing error", "GATEWAY_ERROR");
        }
    }
    
    /**
     * Validate a payment request without processing it
     */
    public boolean validatePaymentRequest(PaymentRequest request) {
        if (!isValidRequest(request)) {
            return false;
        }
        
        PaymentProcessor processor = getPaymentProcessor(request.getPaymentMethod());
        if (processor == null) {
            return false;
        }
        
        return processor.validatePayment(request);
    }
    
    /**
     * Get all supported payment methods
     */
    public List<PaymentMethod> getSupportedPaymentMethods() {
        return paymentProcessors.keySet().stream()
                .sorted()
                .collect(Collectors.toList());
    }
    
    /**
     * Check if a payment method is supported
     */
    public boolean isPaymentMethodSupported(PaymentMethod paymentMethod) {
        return paymentProcessors.containsKey(paymentMethod);
    }
    
    private PaymentProcessor getPaymentProcessor(PaymentMethod paymentMethod) {
        return paymentProcessors.get(paymentMethod);
    }
    
    private boolean isValidRequest(PaymentRequest request) {
        return request != null &&
               request.getTransactionId() != null &&
               request.getAmount() != null &&
               request.getAmount().compareTo(java.math.BigDecimal.ZERO) > 0 &&
               request.getCurrency() != null &&
               request.getPaymentMethod() != null &&
               request.getCustomerId() != null &&
               request.getPaymentDetails() != null;
    }
    
    private PaymentResponse createValidationErrorResponse(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();
        if (request != null) {
            response.setTransactionId(request.getTransactionId());
            response.setAmount(request.getAmount());
            response.setCurrency(request.getCurrency());
            response.setPaymentMethod(request.getPaymentMethod());
        }
        response.setStatus(PaymentStatus.FAILED);
        response.setMessage("Invalid payment request - missing required fields");
        response.setErrorCode("VALIDATION_ERROR");
        return response;
    }
    
    private PaymentResponse createUnsupportedMethodResponse(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();
        response.setTransactionId(request.getTransactionId());
        response.setAmount(request.getAmount());
        response.setCurrency(request.getCurrency());
        response.setPaymentMethod(request.getPaymentMethod());
        response.setStatus(PaymentStatus.FAILED);
        response.setMessage("Payment method not supported: " + request.getPaymentMethod());
        response.setErrorCode("UNSUPPORTED_PAYMENT_METHOD");
        return response;
    }
    
    private PaymentResponse createErrorResponse(PaymentRequest request, String message, String errorCode) {
        PaymentResponse response = new PaymentResponse();
        response.setTransactionId(request.getTransactionId());
        response.setAmount(request.getAmount());
        response.setCurrency(request.getCurrency());
        response.setPaymentMethod(request.getPaymentMethod());
        response.setStatus(PaymentStatus.FAILED);
        response.setMessage(message);
        response.setErrorCode(errorCode);
        return response;
    }
} 