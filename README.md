# Retail Discount Service

A Spring Boot REST API that calculates net payable amounts for retail bills by applying business discount rules.

## Business Rules

1. Employees receive a **30%** discount on non-grocery items.
2. Affiliates receive a **10%** discount on non-grocery items.
3. Customers with over 2 years of loyalty receive a **5%** discount on non-grocery items.
4. For every **$100** on the bill, a flat **$5** discount is applied (e.g. $990 → $45 off).
5. Percentage discounts do **not** apply to grocery items.
6. Only **one** percentage discount applies per bill (the highest applicable rate wins).

## Tech Stack

- Java 17
- Spring Boot 4
- Spring Security
- Spring Data MongoDB
- Docker / Docker Compose
- JUnit 5 + Mockito
- JaCoCo (code coverage)

---

## Prerequisites

- Java 17+
- Maven 3.8+
- Docker & Docker Compose

---

## Running the Application

### 1. Start MongoDB

```bash
docker-compose -f src/main/java/org/abdulmajeed/retaildiscount/docker/docker-compose.yml up -d
```

### 2. Run the Application

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

---

## API Usage

### POST `/api/netPayable`

**Request Body:**
```json
{
  "customer": {
    "customerTypes": ["EMPLOYEE"],
    "customerSince": "2022-01-01"
  },
  "items": [
    {
      "name": "Laptop",
      "category": "NON_GROCERY",
      "price": 200.00,
      "quantity": 1
    },
    {
      "name": "Rice",
      "category": "GROCERY",
      "price": 50.00,
      "quantity": 2
    }
  ]
}
```

**Valid `customerTypes` values:** `EMPLOYEE`, `AFFILIATE`, `CUSTOMER`, `NONE`

**Valid `category` values:** `GROCERY`, `NON_GROCERY`

**Response:**
```json
{
  "subTotal": 300.00,
  "discount": 75.00,
  "netPayable": 225.00
}
```

---

## Running Tests

```bash
mvn test
```

---

## Generating Code Coverage Report (JaCoCo)

```bash
mvn verify
```

The HTML report is generated at:

```
target/site/jacoco/index.html
```

Open it in a browser to view line-by-line coverage.

---

## Building the Project

```bash
mvn clean package
```

The executable JAR is produced at `target/RetailDiscount-0.0.1-SNAPSHOT.jar`.

Run it directly with:

```bash
java -jar target/RetailDiscount-0.0.1-SNAPSHOT.jar
```

---

## Project Structure

```
src/
├── main/java/org/abdulmajeed/retaildiscount/
│   ├── config/          # SecurityConfig, GlobalExceptionHandler
│   ├── conroller/       # BillController
│   ├── dto/             # BillRequest, BillResponse
│   ├── enums/           # CustomerType, ItemCategory
│   ├── model/           # Bill, Customer, Item
│   ├── repository/      # BillRepository
│   └── service/
│       ├── BillService
│       └── discount/    # DiscountCalculator, strategy implementations
└── test/java/org/abdulmajeed/retaildiscount/
    ├── conroller/        # BillControllerTest
    └── service/
        ├── BillServiceTest
        └── discount/     # DiscountCalculatorTest, strategy tests
```
