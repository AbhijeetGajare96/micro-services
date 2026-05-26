# 🛒 Micro-Services — Spring Boot E-Commerce Backend

A production-style **microservices architecture** built with **Spring Boot**, **Spring Cloud**, and **Netflix Eureka**. The system manages products, orders, and inventory through independently deployable services coordinated via a central API Gateway and service registry.

---

## 📐 Architecture

```text
                        ┌──────────────────────────┐
           Client ─────►│      API Gateway          │  :8080
                        │  (Spring Cloud Gateway)   │
                        └───────────┬──────────────┘
                                    │  Routes requests
          ┌─────────────────────────┼──────────────────────┐
          │                         │                      │
  ┌───────▼──────┐        ┌─────────▼───────┐    ┌────────▼────────┐
  │ Product Svc  │        │   Order Svc      │    │ Inventory Svc   │
  │  /api/product│        │  /api/order      │    │ /api/inventory  │
  │  MongoDB     │        │  MySQL / H2      │    │  MySQL / H2     │
  └──────────────┘        └────────┬────────┘    └─────────────────┘
                                   │  WebClient (load-balanced)
                                   └──────► Inventory Svc (stock check)

                        ┌──────────────────────────┐
                        │   Discovery Service       │  :8761
                        │   (Netflix Eureka Server) │
                        └──────────────────────────┘
                         ▲ All services register here
```

---

## 🧩 Services

| Service | Description | Tech |
|---|---|---|
| `api-gateway` | Routes all incoming traffic; Eureka-aware load balancing | Spring Cloud Gateway |
| `discovery-service` | Service registry — all services self-register | Netflix Eureka Server |
| `product-service` | Create & list products | Spring Boot, MongoDB |
| `order-service` | Place orders; checks inventory before saving | Spring Boot, JPA, WebClient |
| `inventory-service` | Stock availability check by SKU code | Spring Boot, JPA |

---

## 🔌 API Endpoints

### Product Service — `POST /api/product`

Create a new product.

#### Request Body

```json
{
  "name": "iPhone 15",
  "description": "Apple smartphone",
  "price": 79999.00
}
```

---

### Product Service — `GET /api/product`

Returns a list of all products.

#### Response

```json
[
  {
    "id": "64abc123",
    "name": "iPhone 15",
    "description": "Apple smartphone",
    "price": 79999.00
  }
]
```

---

### Order Service — `POST /api/order`

Place an order. Internally calls Inventory Service to verify stock before saving.

#### Request Body

```json
{
  "orderLineItemsDtoList": [
    {
      "skuCode": "iphone_15",
      "price": 79999.00,
      "quantity": 1
    }
  ]
}
```

#### Response

```text
Order Place SuccessFully
```

> ⚠️ Throws `IllegalArgumentException` if any item is out of stock.

---

## 🗂️ Project Structure

```text
micro-services/
├── api-gateway/
│   └── src/main/
│       ├── java/.../ApiGatewayApplication.java
│       └── resources/application.properties
├── discovery-service/
│   └── src/main/
│       ├── java/.../DiscoveryServiceApplication.java
│       └── resources/application.properties
├── product-service/
│   └── src/main/java/.../
│       ├── controller/ProductController.java
│       ├── dto/         ProductRequest.java, ProductResponse.java
│       ├── model/       Product.java
│       ├── repository/  ProductRepository.java
│       └── service/     ProductService.java
├── order-service/
│   └── src/main/java/.../
│       ├── config/      WebClientConfig.java
│       ├── controller/  OrderController.java
│       ├── dto/         OrderRequest.java, OrderLineItemsDto.java, InventoryResponse.java
│       ├── model/       Order.java, OrderLineItems.java
│       ├── repository/  OrderRepository.java
│       └── service/     OrderService.java
├── inventory-service/
├── pom.xml
└── api.http
```

---

## ⚙️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.x |
| Service Discovery | Netflix Eureka (Spring Cloud) |
| API Gateway | Spring Cloud Gateway |
| HTTP Client | Spring WebFlux `WebClient` |
| Product DB | MongoDB Atlas |
| Order / Inventory DB | MySQL / H2 |
| Build Tool | Maven |
| Utilities | Lombok, SLF4J |

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- MongoDB Atlas account (or local MongoDB)
- MySQL (for order & inventory services)

---

### 1. Clone the Repository

```bash
git clone https://github.com/AbhijeetGajare96/micro-services.git
cd micro-services/micro-services
```

---

### 2. Start Discovery Service First

```bash
cd discovery-service
mvn spring-boot:run
```

Visit Eureka Dashboard:

```text
http://localhost:8761
```

---

### 3. Start Remaining Services

```bash
# Terminal 2
cd api-gateway && mvn spring-boot:run

# Terminal 3
cd product-service && mvn spring-boot:run

# Terminal 4
cd order-service && mvn spring-boot:run

# Terminal 5
cd inventory-service && mvn spring-boot:run
```

All services will self-register with Eureka on startup.

---

## 🔐 Environment Variables

Update `application.properties` in each service.

```properties
# Discovery Service
server.port=8761
eureka.client.register-with-eureka=false

# Product Service
spring.data.mongodb.uri=mongodb+srv://<user>:<password>@cluster0.mongodb.net/product

# Order Service
spring.datasource.url=jdbc:mysql://localhost:3306/order_service
spring.datasource.username=root
spring.datasource.password=your_password
eureka.client.service-url.defaultZone=http://localhost:8761/eureka

# API Gateway
spring.cloud.gateway.routes[0].uri=lb://product-service
eureka.client.service-url.defaultZone=http://localhost:8761/eureka
```

> ⚠️ Never commit real credentials. Use environment variables or a secrets manager in production.

---

## 🔄 How Order Placement Works

```text
Client
  │
  ▼
POST /api/order  ──►  OrderService
                          │
                          ├── 1. Generate UUID order number
                          ├── 2. Map DTO → OrderLineItems
                          ├── 3. Extract SKU codes
                          │
                          ▼
                    GET inventory-service/api/inventory?skuCode=...
                          │
                          ├── All in stock?  ──YES──► Save Order ✅
                          └──────────────── NO ───► Throw Exception ❌
```

---

## 🧪 Running Tests

```bash
mvn test
```

Product service includes a Spring Boot context load test (`ProductServiceApplicationTests`).

---

## 📌 Notes

- The `WebClientConfig` uses a fixed connection pool with:
  - Maximum 100 connections
  - 15s read/write timeout
  - 30s idle eviction
- `@LoadBalanced` on `WebClient.Builder` enables client-side load balancing via Eureka.
- Order service communicates with inventory using:
  
```text
http://inventory-service/...
```

No hardcoded URLs are required.

---

## 👨‍💻 Author

**Abhijeet Gajare**

GitHub:  
https://github.com/AbhijeetGajare96

---

## 📄 License

This project is licensed under the MIT License.
