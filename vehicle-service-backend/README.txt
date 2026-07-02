╔══════════════════════════════════════════════════════════════════════╗
║                                                                      ║
║  Design and Development of an Automated Vehicle Service              ║
║  Order Management System                                             ║
║                                                                      ║
╠══════════════════════════════════════════════════════════════════════╣
║  Student    │  Samandar Orifjonov                                    ║
║  University │  PDP University                                        ║
║  Programme  │  Software Engineering                                   ║
║  Year       │  4th year  •  Diploma Project  •  2026                 ║
╚══════════════════════════════════════════════════════════════════════╝


┌─────────────────────────────────────────────────────────────────────┐
│  1.  PROGRAMMING LANGUAGES USED                                     │
└─────────────────────────────────────────────────────────────────────┘

  ◆  Java 21          →  Backend primary language
  ◆  JavaScript ES2023→  Frontend (React components)
  ◆  SQL              →  PostgreSQL queries
  ◆  HTML5 / CSS3     →  Frontend pages and styling


┌─────────────────────────────────────────────────────────────────────┐
│  2.  FRAMEWORKS AND TECHNOLOGIES                                    │
└─────────────────────────────────────────────────────────────────────┘

  BACKEND
  ├── Spring Boot 3.4      Web application framework
  ├── Spring Security 6.5  JWT authentication and RBAC
  ├── Spring Data JPA 3.5  Database layer (ORM)
  ├── Hibernate 6.6        JPA implementation
  ├── jjwt 0.11.5          JSON Web Token generation/validation
  ├── Lombok 1.18          Boilerplate code reduction
  ├── Bean Validation      @Valid, @NotBlank, @Positive
  └── Maven 3.9            Build and dependency management

  FRONTEND
  ├── React 19             UI component library (SPA)
  ├── Axios 1.17           HTTP requests + JWT interceptor
  └── CSS3 (custom)        Custom responsive design

  ARCHITECTURE PATTERNS
  ├── REST API             Backend ↔ Frontend communication protocol
  ├── Layered Architecture Controller → Service → Repository → DB
  ├── DTO Pattern          Safe data transfer objects
  ├── State Machine        Automated order status management
  └── RBAC                 Role-Based Access Control (3 roles)


┌─────────────────────────────────────────────────────────────────────┐
│  3.  DATABASE                                                       │
└─────────────────────────────────────────────────────────────────────┘

  Type     :  PostgreSQL 16  (Relational Database)

  Tables:
  ┌──────────────────────────────┬──────────────────────────────────┐
  │ Table Name                   │ Purpose                          │
  ├──────────────────────────────┼──────────────────────────────────┤
  │ users                        │ Users (3 roles)                  │
  │ vehicles                     │ Customer vehicles                │
  │ service_types                │ Service types and pricing        │
  │ service_orders               │ Orders (main table)              │
  │ service_order_assignments    │ Order ↔ Mechanic assignment      │
  │ used_parts                   │ Used spare parts                 │
  │ invoices                     │ Invoices                         │
  └──────────────────────────────┴──────────────────────────────────┘


┌─────────────────────────────────────────────────────────────────────┐
│  4.  ORDER STATE MACHINE                                            │
└─────────────────────────────────────────────────────────────────────┘

  The system enforces strict status transition rules:

    PENDING ──► APPROVED ──► IN_PROGRESS ──► COMPLETED
       │            │              │
       └────────────┴──────────────┴──► CANCELLED

  Rules:
  • A mechanic must be assigned before APPROVED
  • Spare parts can only be added during IN_PROGRESS
  • Invoice can only be generated after COMPLETED
  • COMPLETED and CANCELLED are final states (no further transitions)


┌─────────────────────────────────────────────────────────────────────┐
│  5.  GETTING STARTED                                                │
└─────────────────────────────────────────────────────────────────────┘

  PREREQUISITES
  ┌─────────────────┬──────────────┐
  │ Software        │ Min. Version │
  ├─────────────────┼──────────────┤
  │ Java (JDK)      │ 21           │
  │ Node.js         │ 18           │
  │ PostgreSQL      │ 14           │
  │ Maven           │ 3.8          │
  └─────────────────┴──────────────┘

  ┌─ STEP 1 ─ Create the PostgreSQL database ──────────────────────┐
  │                                                                 │
  │   $ psql -U postgres                                            │
  │   postgres=# CREATE DATABASE vehicle_service_db;               │
  │   postgres=# \q                                                 │
  │                                                                 │
  └─────────────────────────────────────────────────────────────────┘

  ┌─ STEP 2 ─ Configure database credentials ──────────────────────┐
  │                                                                 │
  │   File: vehicle-service-backend/                               │
  │         src/main/resources/application.properties              │
  │                                                                 │
  │   spring.datasource.username = YOUR_USERNAME                   │
  │   spring.datasource.password = YOUR_PASSWORD                   │
  │                                                                 │
  └─────────────────────────────────────────────────────────────────┘

  ┌─ STEP 3 ─ Start the backend ───────────────────────────────────┐
  │                                                                 │
  │   $ cd vehicle-service-backend                                  │
  │   $ mvn spring-boot:run                                         │
  │                                                                 │
  │   ✓  Server URL: http://localhost:8080                          │
  │   ✓  On first startup, admin user and service types            │
  │      are created automatically (DataInitializer)               │
  │                                                                 │
  └─────────────────────────────────────────────────────────────────┘

  ┌─ STEP 4 ─ Start the frontend ──────────────────────────────────┐
  │                                                                 │
  │   $ cd vehicle-service-frontend                                 │
  │   $ npm install                                                 │
  │   $ npm start                                                   │
  │                                                                 │
  │   ✓  Browser URL: http://localhost:3000                         │
  │                                                                 │
  │   ⚠  Both Backend (8080) and Frontend (3000) must be           │
  │      running simultaneously!                                    │
  │                                                                 │
  └─────────────────────────────────────────────────────────────────┘

  ┌─ DEFAULT CREDENTIALS ───────────────────────────────────────────┐
  │                                                                 │
  │   Role          │ Email                  │ Password             │
  │   ─────────────────────────────────────────────────────────    │
  │   Admin         │ admin@vehicle.uz       │ admin123             │
  │   Mechanic      │ moy@vehicle.uz         │ mechanic123          │
  │   Mechanic      │ tormoz@vehicle.uz      │ mechanic123          │
  │   Mechanic      │ diag@vehicle.uz        │ mechanic123          │
  │   Mechanic      │ gildirak@vehicle.uz    │ mechanic123          │
  │   Mechanic      │ kond@vehicle.uz        │ mechanic123          │
  │                                                                 │
  │   New customer: Use the "Register" button on the login page.   │
  │                                                                 │
  └─────────────────────────────────────────────────────────────────┘


┌─────────────────────────────────────────────────────────────────────┐
│  6.  TESTING                                                        │
└─────────────────────────────────────────────────────────────────────┘

  The project includes 28 automated tests:

  ┌─ Unit Tests (Mockito) ─────────────────────────────────────────┐
  │                                                                 │
  │   ServiceOrderServiceTest — 21 tests                           │
  │   ├── Order Creation (3 tests)                                 │
  │   ├── State Machine transitions (9 tests)                      │
  │   ├── Mechanic Assignment (2 tests)                            │
  │   ├── Used Parts & Auto-Pricing (2 tests)                      │
  │   └── Invoice Generation & Payment (5 tests)                   │
  │                                                                 │
  └─────────────────────────────────────────────────────────────────┘

  ┌─ Integration Tests (H2 + MockMvc) ────────────────────────────┐
  │                                                                 │
  │   AuthControllerTest — 6 tests                                 │
  │   ├── Registration (success, duplicate, validation)            │
  │   └── Login (success, wrong password, not found)               │
  │                                                                 │
  └─────────────────────────────────────────────────────────────────┘

  Run all tests:
    $ cd vehicle-service-backend
    $ mvn test


┌─────────────────────────────────────────────────────────────────────┐
│  7.  PROJECT STRUCTURE                                              │
└─────────────────────────────────────────────────────────────────────┘

  vehicle-service-backend/
  └── src/main/java/uz/pdp/vehicle_service/
      ├── controller/     REST API endpoints (HTTP layer)
      ├── service/        Business logic layer
      ├── repository/     Data access layer (JPA)
      ├── entity/         JPA models (table structure)
      ├── dto/            Data Transfer Objects
      ├── security/       JWT filter and Spring Security
      ├── exception/      Global exception handling
      └── config/         DataInitializer (seed data)

  vehicle-service-backend/
  └── src/test/java/uz/pdp/vehicle_service/
      ├── service/        Unit tests (Mockito)
      └── controller/     Integration tests (MockMvc + H2)

  vehicle-service-frontend/
  └── src/
      ├── api/            Axios HTTP client (JWT interceptor)
      ├── components/
      │   ├── LoginForm.jsx           Login / Registration
      │   ├── CustomerDashboard.jsx   Customer panel
      │   ├── ManagerDashboard.jsx    Admin panel
      │   ├── MechanicDashboard.jsx   Mechanic panel
      │   └── layout/                 Header, Sidebar
      └── styles.css      Custom responsive styling


┌─────────────────────────────────────────────────────────────────────┐
│  8.  API ENDPOINTS                                                  │
└─────────────────────────────────────────────────────────────────────┘

  ┌─────────────────────┬────────────────────────────────────────────┐
  │ Endpoint Prefix     │ Purpose                                    │
  ├─────────────────────┼────────────────────────────────────────────┤
  │ POST /api/auth/*    │ Login & Register (public)                  │
  │ GET/POST /api/orders│ Service orders (CRUD, assign, invoice)     │
  │ GET/POST /api/vehicles │ Vehicle management                     │
  │ GET/POST /api/service-types │ Service catalog                   │
  │ GET/POST /api/users │ User management (ADMIN only)              │
  │ GET /api/dashboard  │ Admin statistics                           │
  └─────────────────────┴────────────────────────────────────────────┘


╔══════════════════════════════════════════════════════════════════════╗
║          PDP University  •  BTEC Pearson  •  2026                   ║
╚══════════════════════════════════════════════════════════════════════╝
