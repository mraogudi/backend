package com.paymentgateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

/**
 * Configuration properties for Payment Gateway
 */
@Configuration
@ConfigurationProperties(prefix = "payment.gateway")
@Validated
public class PaymentGatewayConfig {
    
    @NotNull
    @Positive
    private Integer timeout = 30000; // 30 seconds default
    
    @NotNull
    @Positive
    private Integer retryAttempts = 3;
    
    @NotNull
    private List<String> supportedCurrencies = List.of("USD", "EUR", "INR", "GBP");
    
    // Getters and Setters
    public Integer getTimeout() {
        return timeout;
    }
    
    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
    }
    
    public Integer getRetryAttempts() {
        return retryAttempts;
    }
    
    public void setRetryAttempts(Integer retryAttempts) {
        this.retryAttempts = retryAttempts;
    }
    
    public List<String> getSupportedCurrencies() {
        return supportedCurrencies;
    }
    
    public void setSupportedCurrencies(List<String> supportedCurrencies) {
        this.supportedCurrencies = supportedCurrencies;
    }
} 