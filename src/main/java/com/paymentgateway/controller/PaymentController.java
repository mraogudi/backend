package com.paymentgateway.controller;

import com.paymentgateway.model.PaymentMethod;
import com.paymentgateway.model.PaymentRequest;
import com.paymentgateway.model.PaymentResponse;
import com.paymentgateway.service.PaymentGatewayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * REST controller for payment processing operations
 */
@RestController
@RequestMapping("/api/payments")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class PaymentController {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    
    private final PaymentGatewayService paymentGatewayService;
    
    @Autowired
    public PaymentController(PaymentGatewayService paymentGatewayService) {
        this.paymentGatewayService = paymentGatewayService;
    }
    
    /**
     * Process a payment
     */
    @PostMapping("/process")
    public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentRequest request) {
        logger.info("Received payment request for transaction: {}", request.getTransactionId());
        
        try {
            PaymentResponse response = paymentGatewayService.processPayment(request);
            
            // Return appropriate HTTP status based on payment result
            HttpStatus status = response.getStatus().name().equals("SUCCESS") ? 
                               HttpStatus.OK : HttpStatus.BAD_REQUEST;
            
            return ResponseEntity.status(status).body(response);
            
        } catch (Exception e) {
            logger.error("Error processing payment request", e);
            PaymentResponse errorResponse = new PaymentResponse();
            errorResponse.setTransactionId(request.getTransactionId());
            errorResponse.setStatus(com.paymentgateway.model.PaymentStatus.FAILED);
            errorResponse.setMessage("Internal server error");
            errorResponse.setErrorCode("INTERNAL_ERROR");
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Validate a payment request without processing
     */
    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validatePayment(@Valid @RequestBody PaymentRequest request) {
        logger.info("Validating payment request for transaction: {}", request.getTransactionId());
        
        try {
            boolean isValid = paymentGatewayService.validatePaymentRequest(request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("transactionId", request.getTransactionId());
            response.put("valid", isValid);
            response.put("paymentMethod", request.getPaymentMethod());
            
            if (!isValid) {
                response.put("message", "Payment request validation failed");
            } else {
                response.put("message", "Payment request is valid");
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error validating payment request", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("valid", false);
            errorResponse.put("message", "Validation error");
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Get supported payment methods
     */
    @GetMapping("/methods")
    public ResponseEntity<Map<String, Object>> getSupportedPaymentMethods() {
        logger.info("Fetching supported payment methods");
        
        try {
            List<PaymentMethod> supportedMethods = paymentGatewayService.getSupportedPaymentMethods();
            
            Map<String, Object> response = new HashMap<>();
            response.put("supportedMethods", supportedMethods);
            response.put("count", supportedMethods.size());
            
            // Add display names for frontend
            Map<String, String> methodDisplayNames = new HashMap<>();
            for (PaymentMethod method : supportedMethods) {
                methodDisplayNames.put(method.name(), method.getDisplayName());
            }
            response.put("displayNames", methodDisplayNames);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error fetching supported payment methods", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to fetch payment methods");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Check if a specific payment method is supported
     */
    @GetMapping("/methods/{paymentMethod}/supported")
    public ResponseEntity<Map<String, Object>> isPaymentMethodSupported(@PathVariable PaymentMethod paymentMethod) {
        logger.info("Checking support for payment method: {}", paymentMethod);
        
        try {
            boolean isSupported = paymentGatewayService.isPaymentMethodSupported(paymentMethod);
            
            Map<String, Object> response = new HashMap<>();
            response.put("paymentMethod", paymentMethod);
            response.put("supported", isSupported);
            response.put("displayName", paymentMethod.getDisplayName());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error checking payment method support", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to check payment method support");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Payment Gateway");
        response.put("timestamp", java.time.LocalDateTime.now());
        response.put("supportedMethods", paymentGatewayService.getSupportedPaymentMethods().size());
        
        return ResponseEntity.ok(response);
    }
} 