# Database

**Type:** PostgreSQL 16  
**Database name:** vehicle_service_db

## Setup

```bash
psql -U postgres
CREATE DATABASE vehicle_service_db;
\q
```

## Schema

Tables are created **automatically** by Hibernate on first startup (`ddl-auto=update`).  
`schema.sql` is provided for reference only.

## Seed Data

Default users and service types are inserted automatically by `DataInitializer.java` on first run.

| Role     | Email                 | Password    |
|----------|-----------------------|-------------|
| ADMIN    | admin@vehicle.uz      | admin123    |
| MECHANIC | moy@vehicle.uz        | mechanic123 |
| MECHANIC | tormoz@vehicle.uz     | mechanic123 |
| MECHANIC | diag@vehicle.uz       | mechanic123 |
| MECHANIC | gildirak@vehicle.uz   | mechanic123 |
| MECHANIC | kond@vehicle.uz       | mechanic123 |

## Tables

| Table                       | Purpose                        |
|-----------------------------|--------------------------------|
| users                       | All users (3 roles)            |
| vehicles                    | Customer vehicles              |
| service_types               | Service catalog with pricing   |
| service_orders              | Main orders table              |
| service_order_assignments   | Order ↔ Mechanic mapping      |
| used_parts                  | Spare parts used per order     |
| invoices                    | Payment invoices               |
