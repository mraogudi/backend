# Payment Gateway Application

A comprehensive payment gateway application built with **Java Spring Boot** that supports multiple payment methods including Credit Cards, Debit Cards, Net Banking, and UPI payments.

## 🚀 Features

- **Multiple Payment Methods Support**
  - 💳 Credit Card payments
  - 💳 Debit Card payments
  - 🏦 Net Banking payments
  - 📱 UPI payments

- **Robust Architecture**
  - Factory pattern for payment processors
  - Comprehensive validation
  - Error handling and logging
  - RESTful API design

- **Security & Validation**
  - Input validation with Bean Validation
  - Secure payment data handling
  - Masked sensitive information in responses

## 🛠️ Technology Stack

- **Backend**: Java 17, Spring Boot 3.1.5
- **Database**: H2 (In-memory for demo)
- **Build Tool**: Maven
- **Validation**: Jakarta Validation API
- **Logging**: SLF4J with Logback

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## 🔧 Installation & Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd PaymentGateway
   ```

2. **Build the application**
   ```bash
   mvn clean compile
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Verify the application is running**
   - Open your browser and go to: http://localhost:8080/api/payments/health
   - You should see a JSON response indicating the service is UP

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api/payments
```

### Endpoints

#### 1. Process Payment
**POST** `/process`

Process a payment using the specified payment method.

**Request Body Example - Credit Card:**
```json
{
  "transactionId": "TXN123456789",
  "amount": 100.50,
  "currency": "USD",
  "paymentMethod": "CREDIT_CARD",
  "customerId": "CUST001",
  "customerEmail": "customer@example.com",
  "description": "Product purchase",
  "paymentDetails": {
    "type": "credit_card",
    "cardNumber": "4532015112830366",
    "cardHolderName": "John Doe",
    "expiryMonth": "12",
    "expiryYear": "2025",
    "cvv": "123",
    "billingAddress": "123 Main St",
    "zipCode": "12345"
  }
}
```

**Request Body Example - UPI:**
```json
{
  "transactionId": "TXN123456790",
  "amount": 50.00,
  "currency": "INR",
  "paymentMethod": "UPI",
  "customerId": "CUST002",
  "customerEmail": "customer@example.com",
  "description": "Service payment",
  "paymentDetails": {
    "type": "upi",
    "upiId": "customer@paytm",
    "upiPin": "1234",
    "payerName": "John Doe",
    "appName": "PayTM"
  }
}
```

**Success Response:**
```json
{
  "transactionId": "TXN123456789",
  "paymentId": "CC_A1B2C3D4E5F6",
  "status": "SUCCESS",
  "amount": 100.50,
  "currency": "USD",
  "paymentMethod": "CREDIT_CARD",
  "message": "Payment processed successfully",
  "processedAt": "2025-09-19T10:30:00",
  "additionalInfo": {
    "maskedCardNumber": "**** **** **** 0366",
    "cardHolderName": "John Doe"
  }
}
```

#### 2. Validate Payment
**POST** `/validate`

Validate a payment request without processing it.

**Request Body:** Same as process payment
**Response:**
```json
{
  "transactionId": "TXN123456789",
  "valid": true,
  "paymentMethod": "CREDIT_CARD",
  "message": "Payment request is valid"
}
```

#### 3. Get Supported Payment Methods
**GET** `/methods`

**Response:**
```json
{
  "supportedMethods": ["CREDIT_CARD", "DEBIT_CARD", "NET_BANKING", "UPI"],
  "count": 4,
  "displayNames": {
    "CREDIT_CARD": "Credit Card",
    "DEBIT_CARD": "Debit Card",
    "NET_BANKING": "Net Banking",
    "UPI": "UPI"
  }
}
```

#### 4. Check Payment Method Support
**GET** `/methods/{paymentMethod}/supported`

**Response:**
```json
{
  "paymentMethod": "UPI",
  "supported": true,
  "displayName": "UPI"
}
```

#### 5. Health Check
**GET** `/health`

**Response:**
```json
{
  "status": "UP",
  "service": "Payment Gateway",
  "timestamp": "2025-09-19T10:30:00",
  "supportedMethods": 4
}
```

## 💳 Payment Method Details

### Credit Card
- **Required Fields**: cardNumber, cardHolderName, expiryMonth, expiryYear, cvv
- **Optional Fields**: billingAddress, zipCode
- **Validation**: Luhn algorithm, expiry date validation

### Debit Card
- **Required Fields**: cardNumber, cardHolderName, expiryMonth, expiryYear, pin
- **Optional Fields**: bankName, issuerCountry
- **Validation**: Luhn algorithm, expiry date validation

### Net Banking
- **Required Fields**: bankCode, bankName, accountNumber, accountHolderName, ifscCode
- **Optional Fields**: branchName, accountType
- **Supported Banks**: SBI, HDFC, ICICI, AXIS, PNB, BOB, CANARA, UNION, IOB, KOTAK

### UPI
- **Required Fields**: upiId, upiPin
- **Optional Fields**: payerName, payerVpa, deviceId, appName
- **Supported Providers**: paytm, phonepe, googlepay, amazonpay, bhim, ybl, okhdfcbank, okaxis, okicici, oksbi

## 🧪 Testing

### Test Card Numbers
- **Success**: Any valid card number (e.g., 4532015112830366)
- **Declined**: Cards ending with 0000
- **Processing Delay**: Cards ending with 1111
- **Insufficient Funds (Debit)**: Cards ending with 2222

### Test UPI IDs
- **Success**: Any valid UPI ID (e.g., test@paytm)
- **User Declined**: UPI IDs containing "test0000"
- **Insufficient Funds**: UPI IDs containing "test1111"
- **Timeout**: UPI IDs containing "test2222"

### Test Bank Accounts
- **Account Blocked**: HDFC accounts ending with 0000
- **Insufficient Funds**: SBI accounts ending with 1111

## 🔍 Sample cURL Commands

### Process Credit Card Payment
```bash
curl -X POST http://localhost:8080/api/payments/process \
  -H "Content-Type: application/json" \
  -d '{
    "transactionId": "TXN123456789",
    "amount": 100.50,
    "currency": "USD",
    "paymentMethod": "CREDIT_CARD",
    "customerId": "CUST001",
    "customerEmail": "customer@example.com",
    "description": "Test payment",
    "paymentDetails": {
      "type": "credit_card",
      "cardNumber": "4532015112830366",
      "cardHolderName": "John Doe",
      "expiryMonth": "12",
      "expiryYear": "2025",
      "cvv": "123"
    }
  }'
```

### Get Supported Methods
```bash
curl -X GET http://localhost:8080/api/payments/methods
```

### Health Check
```bash
curl -X GET http://localhost:8080/api/payments/health
```

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/paymentgateway/
│   │   ├── PaymentGatewayApplication.java
│   │   ├── config/
│   │   │   └── PaymentGatewayConfig.java
│   │   ├── controller/
│   │   │   └── PaymentController.java
│   │   ├── model/
│   │   │   ├── PaymentRequest.java
│   │   │   ├── PaymentResponse.java
│   │   │   ├── PaymentMethod.java
│   │   │   ├── PaymentStatus.java
│   │   │   ├── PaymentDetails.java
│   │   │   ├── CreditCardDetails.java
│   │   │   ├── DebitCardDetails.java
│   │   │   ├── NetBankingDetails.java
│   │   │   └── UpiDetails.java
│   │   └── service/
│   │       ├── PaymentProcessor.java
│   │       ├── PaymentGatewayService.java
│   │       └── impl/
│   │           ├── CreditCardProcessor.java
│   │           ├── DebitCardProcessor.java
│   │           ├── NetBankingProcessor.java
│   │           └── UpiProcessor.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

## 🔒 Security Considerations

- **PCI DSS Compliance**: In production, ensure PCI DSS compliance for card data
- **Data Encryption**: Encrypt sensitive payment data
- **HTTPS**: Use HTTPS for all payment communications
- **Input Validation**: Comprehensive validation implemented
- **Logging**: Sensitive data is masked in logs

## 🚀 Production Deployment

For production deployment:

1. **Database**: Replace H2 with a production database (PostgreSQL, MySQL)
2. **Security**: Enable Spring Security and implement proper authentication
3. **HTTPS**: Configure SSL/TLS certificates
4. **Monitoring**: Add application monitoring and alerting
5. **Logging**: Configure centralized logging
6. **Environment Variables**: Use environment-specific configurations

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Email: support@paymentgateway.com

---

**Note**: This is a demonstration application. For production use, implement additional security measures, compliance requirements, and integrate with real payment processors. 