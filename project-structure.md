# My-CAP-Project: Structure & Flow Analysis

## Project Overview
**Type**: SAP CAP (Cloud Application Programming Model) - Java-based service with HANA database  
**Build System**: Maven (Java) + Node.js (DB migrations)  
**Server**: Spring Boot running on Java 17  
**Database**: SAP HANA (HDI-Container)

---

## Directory Structure

```
my-cap-project/
├── db/                          # Database schema and data definitions
│   ├── bookshop/
│   │   └── Books.cds            # Books entity (ID, title, stock)
│   ├── emp/
│   │   └── EmpDetails.cds       # Employee entity (ID, name, age, city)
│   ├── data/
│   │   └── my.bookshop-Books.csv # Sample data
│   ├── index.cds                # Namespace configuration (references bookshop & emp)
│   └── package.json             # DB build config
│
├── srv/                         # Service layer (CAP services)
│   ├── model/                   # Type definitions
│   │   ├── types.cds            # MyInput type
│   │   ├── output-types.cds     # MyOutput type
│   │   └── EmpDetails-types.cds # EmpDetails type
│   ├── services/
│   │   └── my-service.cds       # MyService definition (actions & functions)
│   ├── service.cds              # CatalogService definition (Books projection)
│   ├── src/main/java/           # Spring Boot handler logic
│   │   └── customer/my_cap_project/
│   │       ├── handler/
│   │       │   ├── MyServiceHander.java       # Handles MyService actions
│   │       │   └── CatalogServiceHandler.java # Handles CatalogService events
│   │       ├── serviceDAO/
│   │       │   └── EmployeeServiceDAO.java   # Database access for employee data
│   │       └── Application.java              # Spring Boot entry point
│   └── pom.xml                  # Maven dependencies (CDS, Spring Boot)
│
├── mta.yaml                     # Multi-Target App deployment config
│   ├── my-cap-project-srv       # Java service module
│   └── my-cap-project-db-deployer # HANA DB deployment
│
├── package.json                 # Node.js CDS toolkit config
├── requests.http                # HTTP test endpoints
└── .cdsrc.json                  # CDS configuration (requires: db=hana)
```

---

## Data Models & Services

### Database Entities

#### 1. **Books** (namespace: `my.bookshop`)
```cds
entity Books {
    key ID: Integer;
    title: String;
    stock: Integer;
}
```
- **Purpose**: Catalog management
- **Access**: Via CatalogService

#### 2. **EmpDetails** (namespace: `my.emp`)
```cds
entity EmpDetails {
    key ID: UUID;
    name: String;
    age: Integer;
    city: String;
}
```
- **Purpose**: Employee information
- **Access**: Via MyService's processData action

### Services

#### 1. **CatalogService** (OData v4)
```cds
service CatalogService {
    entity Books as projection on BooksDB;
}
```
- **Endpoint**: `/odata/v4/CatalogService/Books`
- **Operations**: READ, CREATE, UPDATE, DELETE
- **Handler**: `CatalogServiceHandler.java`
  - **@Before READ**: Logs "Books READ event before"
  - **@On READ**: Logs "Books READ Event Triggered"
  - **@After READ**: Logs result list
  - **@On CREATE**: Modifies title with "Modified " prefix

#### 2. **MyService** (Custom Service)
```cds
service MyService {
    action processData(data: MyInput) returns EmpDetails;
    function readProcessData() returns MyOutput;
}
```
- **Endpoint**: `/odata/v4/MyService/processData`
- **Handler**: `MyServiceHander.java`
  - **processData**: Accepts MyInput, calls `EmployeeServiceDAO.saveEmpDetails()`, returns EmpDetails
  - **readProcessData**: Returns all employees via `EmployeeServiceDAO.getAllEmp()`

---

## Data Flow

### Flow 1: Create/Read Books
1. Client sends **POST/GET** → `/odata/v4/CatalogService/Books`
2. **CatalogServiceHandler** intercepts
   - `@Before READ` → Log
   - `@On READ` → Log
   - `@After READ` → Log and return result
   - `@On CREATE` → Prepend "Modified " to title
3. **PersistenceService** (db autowired) handles actual DB I/O
4. Response sent to client

### Flow 2: Process Employee Data
1. Client sends **POST** → `/odata/v4/MyService/processData` with JSON payload:
   ```json
   { "data": { "name": "...", "age": ..., "city": "..." } }
   ```
2. **MyServiceHander** intercepts
   - Logs parameter info
   - Calls `EmployeeServiceDAO.saveEmpDetails(data)`
3. **EmployeeServiceDAO** (custom DAO layer)
   - Saves employee data to HANA database
   - Returns EmpDetails object
4. Response (EmpDetails) sent to client

### Flow 3: Read All Employees
1. Client sends **GET** → `/odata/v4/MyService/readProcessData`
2. **MyServiceHander** intercepts
   - Calls `EmployeeServiceDAO.getAllEmp()`
3. **EmployeeServiceDAO** queries all employees
4. Returns MyOutput (name, age, city)

---

## Technology Stack

| Layer        | Technology                          |
|--------------|-------------------------------------|
| **Framework**| SAP CAP (Cloud Application Model)   |
| **Runtime**  | Spring Boot with CDS                |
| **Java**     | JDK 17                              |
| **Database** | SAP HANA (hdi-container)            |
| **API**      | OData v4                            |
| **Build**    | Maven (Java) + npm (DB)             |
| **Deployment**| Multi-Target App (MTA)              |

---

## Build & Deployment

### Local Development
```bash
npm install                    # Install CDS toolkit
mvn clean package              # Build Java service
cds watch                       # Watch mode for local development
```

### Production Deployment (Cloud)
- **mta.yaml** orchestrates deployment:
  1. Build `my-cap-project-srv` (Java service) → `target/*-exec.jar`
  2. Deploy `my-cap-project-db-deployer` → HANA HDI container
  3. Service exposes OData endpoints
  4. Requires HANA database service

---

## Test Endpoints

**Create Book** (POST):
```http
POST http://localhost:8080/odata/v4/CatalogService/Books
Content-Type: application/json

{
  "ID": 4,
  "title": "CAP Book",
  "stock": 10
}
```

**Process Employee Data** (POST):
```http
POST http://localhost:8080/odata/v4/MyService/processData
Content-Type: application/json

{
  "data": {
    "name": "My Love",
    "age": 30,
    "city": "Patna"
  }
}
```

---

## Key Characteristics

✅ **Event-Driven Architecture**: Uses @Before, @On, @After handlers  
✅ **Service Composition**: Multiple services expose domain entities  
✅ **Type Safety**: Strong typing with CDS types  
✅ **Database Abstraction**: Persistence service abstracts HANA details  
✅ **OData Standard**: RESTful APIs via OData v4 protocol  
✅ **Modular Design**: Clear separation of models, services, handlers, and DAOs  
