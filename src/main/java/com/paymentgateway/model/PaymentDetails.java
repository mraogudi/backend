package com.paymentgateway.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Abstract base class for payment method specific details
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = CreditCardDetails.class, name = "credit_card"),
    @JsonSubTypes.Type(value = DebitCardDetails.class, name = "debit_card"),
    @JsonSubTypes.Type(value = NetBankingDetails.class, name = "net_banking"),
    @JsonSubTypes.Type(value = UpiDetails.class, name = "upi")
})
public abstract class PaymentDetails {
    
    public abstract PaymentMethod getPaymentMethod();
    public abstract boolean isValid();
} 