package com.paymentgateway.model;

import jakarta.validation.constraints.*;
import org.apache.commons.lang3.StringUtils;

/**
 * Net banking payment details
 */
public class NetBankingDetails extends PaymentDetails {
    
    @NotBlank(message = "Bank code is required")
    @Size(min = 2, max = 10, message = "Bank code must be between 2 and 10 characters")
    private String bankCode;
    
    @NotBlank(message = "Bank name is required")
    @Size(min = 2, max = 100, message = "Bank name must be between 2 and 100 characters")
    private String bankName;
    
    @NotBlank(message = "Account number is required")
    @Pattern(regexp = "^[0-9]{9,18}$", message = "Invalid account number format")
    private String accountNumber;
    
    @NotBlank(message = "Account holder name is required")
    @Size(min = 2, max = 100, message = "Account holder name must be between 2 and 100 characters")
    private String accountHolderName;
    
    @NotBlank(message = "IFSC code is required")
    @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$", message = "Invalid IFSC code format")
    private String ifscCode;
    
    private String branchName;
    private String accountType;
    
    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.NET_BANKING;
    }
    
    @Override
    public boolean isValid() {
        return StringUtils.isNotBlank(bankCode) &&
               StringUtils.isNotBlank(bankName) &&
               StringUtils.isNotBlank(accountNumber) &&
               StringUtils.isNotBlank(accountHolderName) &&
               StringUtils.isNotBlank(ifscCode) &&
               accountNumber.matches("^[0-9]{9,18}$") &&
               ifscCode.matches("^[A-Z]{4}0[A-Z0-9]{6}$");
    }
    
    // Getters and Setters
    public String getBankCode() {
        return bankCode;
    }
    
    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }
    
    public String getBankName() {
        return bankName;
    }
    
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public String getAccountHolderName() {
        return accountHolderName;
    }
    
    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }
    
    public String getIfscCode() {
        return ifscCode;
    }
    
    public void setIfscCode(String ifscCode) {
        this.ifscCode = ifscCode;
    }
    
    public String getBranchName() {
        return branchName;
    }
    
    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }
    
    public String getAccountType() {
        return accountType;
    }
    
    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }
    
    // Utility method to get masked account number for display
    public String getMaskedAccountNumber() {
        if (StringUtils.isBlank(accountNumber) || accountNumber.length() < 4) {
            return "****";
        }
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }
} 