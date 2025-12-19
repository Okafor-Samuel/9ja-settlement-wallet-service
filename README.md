# Wallet Service API – 9JA Settlement Assessment

## Overview
This is a robust Spring Boot backend service designed to manage digital wallet operations. It provides high-integrity financial processing, ensuring that all money movements are **atomic**, **idempotent**, and **accurate**.



---

## Key Features
- **Wallet Management** – Create and retrieve wallet details.
- **Transaction Integrity** – Atomic credit and debit operations with balance validation (no negative balances).
- **Fund Transfers** – Atomic all-or-nothing transfers between wallets using database transactions.
- **Idempotency** – Strict enforcement of `idempotency_key` to prevent duplicate transaction processing.
- **Financial Precision** – All monetary values are handled in **minor units** (`Long`) to avoid floating-point errors.

---

## Tech Stack
- **Language:** Java 17  
- **Framework:** Spring Boot 3.x  
- **Database:** PostgreSQL (H2 for local testing)  
- **Documentation:** OpenAPI 3.0 / Swagger UI  
- **Build Tool:** Maven  

---

## Setup & Installation

### Prerequisites
- Java 17+
- Maven 3.6+
- PostgreSQL (or H2 for local testing)

---

## Steps to Run

### 1. Clone the Repository
```bash
git clone https://github.com/Okafor-Samuel/9ja-settlement-wallet-service.git
cd 9ja-settlement-wallet-service
```

---
## 2. Configure the Database
`` Update src/main/resources/application.properties with your credentials:``

``` 
Properties

spring.datasource.url=jdbc:postgresql://localhost:5432/wallet_db
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```
---
## 3. Build the Project
```Bash

mvn clean install
```
---

## 4. Run the Application
``` Bash

mvn spring-boot:run
```

---

## 5. Access API Documentation
Once the server is running, you can explore the endpoints and documentation via Swagger UI: http://localhost:8080/swagger-ui.html

---

### API Documentation & Examples
## 1. Create a Wallet
``Endpoint: POST /api/v1/wallets``

```Bash

curl -X POST http://localhost:8080/api/v1/wallets \
-H "Content-Type: application/json" \
-d '{
  "walletName": "Main Savings",
  "currency": "NGN"
}'
```
---

## 2. Credit a Wallet
``Endpoint: POST /api/v1/transactions``

Amount is in minor units (e.g. 100000 = ₦1,000.00)

``` Bash

curl -X POST http://localhost:8080/api/v1/transactions \
-H "Content-Type: application/json" \
-d '{
  "walletId": 1,
  "amount": 100000,
  "type": "CREDIT",
  "idempotencyKey": "unique-uuid-001"
}'
```
---

## 3. Transfer Between Wallets
``Endpoint: POST /api/v1/transfers``

This operation is atomic. If the sender has insufficient funds, the entire operation fails.

```Bash

curl -X POST http://localhost:8080/api/v1/transfers \
-H "Content-Type: application/json" \
-d '{
  "senderWalletId": 1,
  "receiverWalletId": 2,
  "amount": 50000,
  "idempotencyKey": "transfer-uuid-999"
}'
```
---

## 4. Get Wallet Details
`` Endpoint: GET /api/v1/wallets/{id} ``

```Bash

curl -X GET http://localhost:8080/api/v1/wallets/1
```

---

### Technical Considerations
---

## Atomic Operations
All balance-changing operations are wrapped in @Transactional boundaries. Database-level locking ensures consistency and durability, even under concurrent access or system failure. If any part of a transfer fails (e.g., receiver wallet not found), the entire transaction rolls back.

## Idempotency Logic
* **The system checks if the provided idempotency_key exists in the transactions table:**

* If found, the original response is returned without re-processing.

* If not found, the transaction is processed and the key is persisted.

## Minor Units for Money
* **To guarantee precision and avoid the known issues with floating-point arithmetic (double/float):**

* ₦1.00 is stored as 100 (Kobo).

* All arithmetic uses Long.

* Conversion to major units is only done at the presentation layer if required.

## Submission Details
* **Candidate:** Samuel Okafor

* **Position:** Backend Engineer

* **Company:** 9JA Settlement

* **Date:** December 2025

