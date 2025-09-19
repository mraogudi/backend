package com.paymentgateway.model;

import jakarta.validation.constraints.*;
import org.apache.commons.lang3.StringUtils;

/**
 * UPI payment details
 */
public class UpiDetails extends PaymentDetails {
    
    @NotBlank(message = "UPI ID is required")
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+$", message = "Invalid UPI ID format")
    private String upiId;
    
    @NotBlank(message = "UPI PIN is required")
    @Pattern(regexp = "^[0-9]{4,6}$", message = "Invalid UPI PIN format")
    private String upiPin;
    
    private String payerName;
    private String payerVpa;
    private String deviceId;
    private String appName;
    
    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.UPI;
    }
    
    @Override
    public boolean isValid() {
        return StringUtils.isNotBlank(upiId) &&
               StringUtils.isNotBlank(upiPin) &&
               upiId.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+$") &&
               upiPin.matches("^[0-9]{4,6}$");
    }
    
    // Getters and Setters
    public String getUpiId() {
        return upiId;
    }
    
    public void setUpiId(String upiId) {
        this.upiId = upiId;
    }
    
    public String getUpiPin() {
        return upiPin;
    }
    
    public void setUpiPin(String upiPin) {
        this.upiPin = upiPin;
    }
    
    public String getPayerName() {
        return payerName;
    }
    
    public void setPayerName(String payerName) {
        this.payerName = payerName;
    }
    
    public String getPayerVpa() {
        return payerVpa;
    }
    
    public void setPayerVpa(String payerVpa) {
        this.payerVpa = payerVpa;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public String getAppName() {
        return appName;
    }
    
    public void setAppName(String appName) {
        this.appName = appName;
    }
    
    // Utility method to get masked UPI ID for display
    public String getMaskedUpiId() {
        if (StringUtils.isBlank(upiId) || !upiId.contains("@")) {
            return "****@****";
        }
        String[] parts = upiId.split("@");
        if (parts[0].length() <= 2) {
            return "****@" + parts[1];
        }
        return parts[0].substring(0, 2) + "****@" + parts[1];
    }
} 