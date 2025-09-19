package com.paymentgateway.model;

import jakarta.validation.constraints.*;
import org.apache.commons.lang3.StringUtils;

/**
 * Debit card payment details
 */
public class DebitCardDetails extends PaymentDetails {
    
    @NotBlank(message = "Card number is required")
    @Pattern(regexp = "^[0-9]{13,19}$", message = "Invalid card number format")
    private String cardNumber;
    
    @NotBlank(message = "Card holder name is required")
    @Size(min = 2, max = 100, message = "Card holder name must be between 2 and 100 characters")
    private String cardHolderName;
    
    @NotBlank(message = "Expiry month is required")
    @Pattern(regexp = "^(0[1-9]|1[0-2])$", message = "Invalid expiry month")
    private String expiryMonth;
    
    @NotBlank(message = "Expiry year is required")
    @Pattern(regexp = "^[0-9]{4}$", message = "Invalid expiry year")
    private String expiryYear;
    
    @NotBlank(message = "PIN is required")
    @Pattern(regexp = "^[0-9]{4,6}$", message = "Invalid PIN format")
    private String pin;
    
    private String bankName;
    private String issuerCountry;
    
    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.DEBIT_CARD;
    }
    
    @Override
    public boolean isValid() {
        return StringUtils.isNotBlank(cardNumber) &&
               StringUtils.isNotBlank(cardHolderName) &&
               StringUtils.isNotBlank(expiryMonth) &&
               StringUtils.isNotBlank(expiryYear) &&
               StringUtils.isNotBlank(pin) &&
               cardNumber.matches("^[0-9]{13,19}$") &&
               expiryMonth.matches("^(0[1-9]|1[0-2])$") &&
               expiryYear.matches("^[0-9]{4}$") &&
               pin.matches("^[0-9]{4,6}$");
    }
    
    // Getters and Setters
    public String getCardNumber() {
        return cardNumber;
    }
    
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }
    
    public String getCardHolderName() {
        return cardHolderName;
    }
    
    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }
    
    public String getExpiryMonth() {
        return expiryMonth;
    }
    
    public void setExpiryMonth(String expiryMonth) {
        this.expiryMonth = expiryMonth;
    }
    
    public String getExpiryYear() {
        return expiryYear;
    }
    
    public void setExpiryYear(String expiryYear) {
        this.expiryYear = expiryYear;
    }
    
    public String getPin() {
        return pin;
    }
    
    public void setPin(String pin) {
        this.pin = pin;
    }
    
    public String getBankName() {
        return bankName;
    }
    
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
    
    public String getIssuerCountry() {
        return issuerCountry;
    }
    
    public void setIssuerCountry(String issuerCountry) {
        this.issuerCountry = issuerCountry;
    }
    
    // Utility method to get masked card number for display
    public String getMaskedCardNumber() {
        if (StringUtils.isBlank(cardNumber) || cardNumber.length() < 4) {
            return "****";
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }
} 