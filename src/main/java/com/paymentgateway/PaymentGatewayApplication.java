package com.paymentgateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

/**
 * Main Spring Boot application class for Payment Gateway
 */
@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
public class PaymentGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentGatewayApplication.class, args);
        System.out.println("\n===========================================");
        System.out.println("🚀 Payment Gateway Application Started!");
        System.out.println("===========================================");
        System.out.println("📍 API Base URL: http://localhost:8080/api/payments");
        System.out.println("🔍 Health Check: http://localhost:8080/api/payments/health");
        System.out.println("📋 Supported Methods: http://localhost:8080/api/payments/methods");
        System.out.println("===========================================");
        System.out.println("💳 Supported Payment Methods:");
        System.out.println("   • Credit Card");
        System.out.println("   • Debit Card");
        System.out.println("   • Net Banking");
        System.out.println("   • UPI");
        System.out.println("===========================================\n");
    }
} 