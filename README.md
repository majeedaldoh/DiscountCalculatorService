# Retail Discount Service

A Spring Boot REST API that calculates net payable amounts for retail bills by applying business discount rules.

## Low-Level Design (UML Class Diagram)

> Source file: [`docs/lld-diagram.mmd`](docs/lld-diagram.mmd)

```mermaid
classDiagram
    direction TB

    class CustomerType {
        <<enumeration>>
        EMPLOYEE
        AFFILIATE
        CUSTOMER
        NONE
    }

    class ItemCategory {
        <<enumeration>>
        GROCERY
        NON_GROCERY
    }

    class Customer {
        -String             name
        -String             mobileNumber
        -String             email
        -List~CustomerType~ customerTypes
        -LocalDate          customerSince
        +boolean isLoyal()
    }

    class Item {
        -String       name
        -ItemCategory category
        -double       price
        -int          quantity
    }

    class Bill {
        -String        id
        -Customer      customer
        -List~Item~    items
        -double        subtotal
        -double        totalDiscount
        -double        netPayable
        -LocalDateTime createdAt
        +double calculateSubTotal()
        +double calculateNonGroceryTotal()
    }

    class BillRequest {
        <<DTO>>
        -Customer   customer
        -List~Item~ items
    }

    class BillResponse {
        <<DTO>>
        -double subTotal
        -double discount
        -double netPayable
    }

    class DiscountStrategy {
        <<interface>>
        +boolean isApplicable(Customer)*
        +double  getDiscountRate(Customer)*
    }

    class EmployeeDiscountStrategy {
        +boolean isApplicable(Customer)
        +double  getDiscountRate(Customer) : 0.30
    }

    class AffiliateDiscountStrategy {
        +boolean isApplicable(Customer)
        +double  getDiscountRate(Customer) : 0.10
    }

    class CustomerDiscountStrategy {
        +boolean isApplicable(Customer)
        +double  getDiscountRate(Customer) : 0.05
    }

    class DiscountCalculator {
        <<Component>>
        -List~DiscountStrategy~ strategies
        +BillResponse calculateDiscount(Bill)
    }

    class BillRepository {
        <<MongoRepository>>
        +save(Bill)
    }

    class BillService {
        <<Service>>
        -DiscountCalculator discountCalculator
        -BillRepository     billRepository
        +BillResponse calculateNetPayable(BillRequest)
    }

    class BillController {
        <<RestController>>
        -BillService billService
        +ResponseEntity~BillResponse~ calculateNetPayable(BillRequest)
    }

    class GlobalExceptionHandler {
        <<RestControllerAdvice>>
        +handleValidationErrors(MethodArgumentNotValidException)
        +handleGenericError(Exception)
    }

    class SecurityConfig {
        <<Configuration>>
        +SecurityFilterChain securityFilterChain(HttpSecurity)
    }

    DiscountStrategy      <|..  EmployeeDiscountStrategy  : implements
    DiscountStrategy      <|..  AffiliateDiscountStrategy : implements
    DiscountStrategy      <|..  CustomerDiscountStrategy  : implements

    Bill                  *--   Customer                  : has
    Bill                  *--   "1..*" Item               : has
    BillRequest           *--   Customer                  : contains
    BillRequest           *--   "1..*" Item               : contains

    Customer              -->   CustomerType              : typed by
    Item                  -->   ItemCategory              : categorised by

    BillController        -->   BillService               : delegates to
    BillService           -->   DiscountCalculator        : calls
    BillService           -->   BillRepository            : persists via
    DiscountCalculator    -->   DiscountStrategy          : selects best
    DiscountCalculator    ..>   BillResponse              : produces
    BillService           ..>   BillRequest               : receives
    BillService           ..>   BillResponse              : returns
    BillService           ..>   Bill                      : creates
    BillRepository        ..>   Bill                      : stores
```

---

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
- SonarQube (static analysis)

---

## Prerequisites

- Java 17+
- Docker & Docker Compose
- Make

---

## One-Command Full Deployment

For a fresh clone with nothing pre-installed (except Docker and Make), this single command does everything:

```bash
make full-start
```

What it does in order:
1. Pulls and starts **MongoDB** — waits until healthy before proceeding
2. **Builds** the JAR (`./mvnw clean package`)
3. Runs all **unit tests**
4. Generates the **JaCoCo coverage** report
5. Builds the **Docker image** for the app
6. Starts the **app container** — connected to MongoDB
7. Pulls and Run the *SonarQube* - ready At localhost:9000

The API will be available at `http://localhost:8080`.

---

## All Available Make Commands

| Command | Description |
|---|---|
| `make full-start` | Full deployment from scratch (see above) |
| `make build` | Build the JAR (skip tests) |
| `make test` | Run unit tests |
| `make coverage` | Run tests + generate JaCoCo coverage report |
| `make sonar SONAR_TOKEN=<token>` | Run SonarQube analysis |
| `make sonar-up` | Start SonarQube container and wait until ready |
| `make docker-build` | Build the app Docker image |
| `make docker-mongo-up` | Start only MongoDB container |
| `make docker-app-up` | Start only the app container |
| `make docker-up` | Start all services (MongoDB + app + SonarQube) |
| `make docker-down` | Stop all services |
| `make clean` | Clean build artifacts |

---

## Running Locally (without Docker app container)

### 1. Start MongoDB

```bash
make docker-mongo-up
```

### 2. Run the application

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

---

## Running with Docker (full stack manually)

### 1. Configure credentials (optional)

```bash
cp src/main/java/org/abdulmajeed/retaildiscount/docker/.env.example \
   src/main/java/org/abdulmajeed/retaildiscount/docker/.env
# Edit .env with your credentials
```

### 2. Build the Docker image

```bash
make docker-build
```

### 3. Start all services

```bash
make docker-up
```

---

## API Usage

### POST `/api/netPayable`

**Request Body:**
```json
{
  "customer": {
    "name": "John Doe",
    "mobileNumber": "+1234567890",
    "email": "john@example.com",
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

### Health Check

```
GET http://localhost:8080/actuator/health
```

---

## Running Tests

```bash
make test
```

---

## Code Coverage Report (JaCoCo)

```bash
make coverage
```

HTML report generated at `target/site/jacoco/index.html` — open in a browser for line-by-line coverage.

---

## Static Analysis (SonarQube)

### 1. Start SonarQube

```bash
make sonar-up
```

Waits until SonarQube is healthy (first boot takes ~60s). Dashboard available at `http://localhost:9000` — default login: `admin` / `admin`.

### 2. Generate a token

Go to **Administration → Security → Users → Tokens** and create a new token.

### 3. Run the analysis

```bash
make sonar SONAR_TOKEN=<your-token>
```

Results appear in the SonarQube dashboard at `http://localhost:9000/projects`.

---

## Building the JAR

```bash
make build
java -jar target/RetailDiscount-0.0.1-SNAPSHOT.jar
```

---

## Project Structure

```
.
├── Makefile                          # All build/test/docker/sonar commands
├── src/
│   ├── main/java/org/abdulmajeed/retaildiscount/
│   │   ├── config/                  # SecurityConfig, GlobalExceptionHandler
│   │   ├── conroller/               # BillController
│   │   ├── docker/                  # Dockerfile, docker-compose.yml, .env.example
│   │   │   └── build/               # build.sh, push-dev.sh, push-qa.sh
│   │   ├── dto/                     # BillRequest, BillResponse
│   │   ├── enums/                   # CustomerType, ItemCategory
│   │   ├── model/                   # Bill, Customer, Item
│   │   ├── repository/              # BillRepository
│   │   └── service/
│   │       ├── BillService
│   │       └── discount/            # DiscountCalculator, strategy implementations
│   └── test/java/org/abdulmajeed/retaildiscount/
│       ├── conroller/               # BillControllerTest (MockMvc + MockitoBean)
│       └── service/
│           ├── BillServiceTest      # Mockito mocks for calculator & repository
│           └── discount/            # DiscountCalculatorTest, strategy unit tests
└── target/site/jacoco/index.html    # Coverage report (after make coverage)
```
