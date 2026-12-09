# Order Fulfillment System – Microservices Architecture

A backend Order Fulfillment System built using **Java, Spring Boot, Spring Cloud, MySQL, and Keycloak**. The application follows a microservices architecture to manage customer orders, inventory reservations, service discovery, API routing, and secure authentication.

## Project Overview

The Order Fulfillment System is designed to manage the complete order creation and inventory reservation process.

Customers can authenticate using Keycloak, create orders, and view their own order history. The Order Service communicates with the Inventory Service to check and reserve available stock.

The application uses Eureka for service discovery and an API Gateway as the central entry point for client requests.

## Architecture

```text
                    CLIENT
                      |
                      |
               KEYCLOAK SERVER
                Authentication
                      |
                 JWT Access Token
                      |
                      v
                API GATEWAY
                  :8080
                      |
             -------------------
             |                 |
             v                 v
        ORDER SERVICE     INVENTORY SERVICE
           :8081                :8082
             |                   |
             |                   |
          MySQL DB             MySQL DB
          order_db           inventory_db
             |
             |
       INVENTORY SERVICE
       (Stock Reservation)

          EUREKA SERVER
              :8761
       Service Discovery
```

## Microservices

| Service | Port | Responsibility |
|---|---:|---|
| Eureka Server | 8761 | Service registration and discovery |
| API Gateway | 8080 | Central API entry point and JWT authentication |
| Order Service | 8081 | Order creation and order management |
| Inventory Service | 8082 | Inventory management and stock reservation |
| Keycloak | 8180 | Authentication and JWT token generation |

## Technology Stack

### Backend
- Java
- Spring Boot
- Spring MVC
- Spring Data JPA
- Hibernate
- Spring Cloud Gateway
- Spring Cloud Netflix Eureka
- OpenFeign

### Database
- MySQL
- Hibernate ORM

### Security
- Keycloak
- OAuth 2.0
- JWT (JSON Web Token)
- Spring Security Resource Server

### Development Tools
- IntelliJ IDEA
- Maven
- Postman
- Git and GitHub

## Main Features

### 1. Order Management
- Create customer orders.
- Generate unique UUIDs for orders.
- Maintain order status.
- Retrieve orders using their unique IDs.
- Support pagination and sorting.
- Associate each order with its authenticated customer.

### 2. Inventory Management
- Maintain product stock information.
- Reserve inventory for customer orders.
- Validate available stock.
- Return reservation status to the Order Service.
- Handle stock reservation failures.

### 3. Customer-wise Order Access
The system ensures that customers can access only their own orders.

- Customer identity is extracted from the authenticated JWT.
- Keycloak's unique user ID (`sub` claim) is stored as `customerId`.
- Spring Data JPA filters orders using the customer ID.
- Customers cannot retrieve another customer's order by changing the order UUID.

### 4. Service Discovery
Eureka Server manages microservice registration and discovery.

Services register themselves with Eureka and can communicate using service names instead of hardcoded host addresses.

### 5. API Gateway
The API Gateway acts as the entry point for client requests.

Responsibilities:
- Route requests to the appropriate microservice.
- Validate JWT access tokens.
- Integrate with Eureka for service discovery.
- Forward authorized requests to backend services.

### 6. Authentication and Authorization
Keycloak handles customer authentication.

- Users authenticate through Keycloak.
- Keycloak generates an access token.
- The client sends the JWT as a Bearer token.
- Spring Security validates the token.
- The application extracts the authenticated user's identity.

**Authentication Flow**

Customer
   |
   v
Login through Keycloak
   |
   v
Keycloak validates credentials
   |
   v
JWT Access Token Generated
   |
   v
Client sends Bearer Token
   |
   v
API Gateway validates JWT
   |
   v
Order Service validates JWT
   |
   v
Extract Customer ID from JWT
   |
   v
Process Customer Request

**Order Creation Flow**

Customer
   |
   v
API Gateway
   |
   v
Order Service
   |
   v
Generate Order UUID
   |
   v
Call Inventory Service
   |
   v
Check Available Stock
   |
   v
Reserve Inventory
   |
   v
Return Reservation Status
   |
   v
Save Order in MySQL
   |
   v
Return Order Response

Order Status

Status

Description

RESERVED

Inventory successfully reserved

REJECTED

Inventory reservation unsuccessful

API Endpoints

**Base URL through API Gateway:**

http://localhost:8080

Order Service

Method

Endpoint

Description

POST

/api/orders

Create a new order

GET

/api/orders

Retrieve authenticated customer's orders

GET

/api/orders/{id}

Retrieve a specific order belonging to the authenticated customer

**Example: Create Order**

Request

POST http://localhost:8080/api/orders

Headers

Authorization: Bearer <ACCESS_TOKEN>
Content-Type: application/json

Request Body

{
  "sku": "LAPTOP-101",
  "quantity": 2
}

**Example: Get Customer Orders
**
GET http://localhost:8080/api/orders

Optional pagination:

GET http://localhost:8080/api/orders?page=0&size=20

The API returns only orders belonging to the authenticated customer.

Database Design

Order Database

Database: order_db

Main table: customer_orders

Column

Description

id

Unique order UUID

customer_id

Keycloak user ID

sku

Product identifier

quantity

Ordered quantity

status

Order status

created_at

Order creation timestamp

Inventory Database

Database: inventory_db

Stores inventory and reservation-related information.

The Inventory Service manages stock availability and reservation records.

Project Setup and Execution

Prerequisites

Install the following:

JDK

Maven

MySQL Server

Keycloak

IntelliJ IDEA or another Java IDE

Git

Step 1: Clone the Repository

git clone <YOUR_GITHUB_REPOSITORY_URL>
cd order-fulfillment

Step 2: Configure MySQL

Create the databases:

CREATE DATABASE order_db;
CREATE DATABASE inventory_db;

Configure database credentials in the respective service configuration files or environment variables.

Step 3: Start Keycloak

Open CMD:

cd C:\keycloak\bin
kc.bat start-dev --http-port=8180

Configure the following in Keycloak:

Realm: fulfillment-realm

Client ID: post-order

Configure the appropriate client authentication and redirect URI settings.

Issuer URL:

http://localhost:8180/realms/fulfillment-realm

Step 4: Start Eureka Server

Run the Eureka Server Spring Boot application.

Dashboard:

http://localhost:8761

Step 5: Start Inventory Service

Run the Inventory Service Spring Boot application.

Port: 8082

Step 6: Start Order Service

Run the Order Service Spring Boot application.

Port: 8081

Step 7: Start API Gateway

Run the API Gateway Spring Boot application.

Port: 8080

Step 8: Test Using Postman

Authenticate using Keycloak.

Generate an access token.

Add the token in the Authorization tab as Bearer Token.

Create an order.

Retrieve customer orders.

Verify customer-wise order access.

Configuration Reference

Component

Local URL

Eureka Dashboard

http://localhost:8761

API Gateway

http://localhost:8080

Order Service

http://localhost:8081

Inventory Service

http://localhost:8082

Keycloak

http://localhost:8180

Future Enhancements

Implement distributed transactions using Saga Pattern.

Add centralized logging and monitoring.

Integrate Docker and Docker Compose.

Implement circuit breakers using Resilience4j.

Add automated unit and integration testing.

Implement centralized configuration management.

Add CI/CD pipelines using GitHub Actions.

Author

Aryan Gupta

Java Backend Developer | Spring Boot | Microservices | SQL | REST APIs

