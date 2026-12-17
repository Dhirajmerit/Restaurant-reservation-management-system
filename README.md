# 🍽️ Restaurant Reservation Management System

<div align="center">

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge\&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?style=for-the-badge\&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-336791?style=for-the-badge\&logo=postgresql)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge\&logo=apachemaven)
![REST API](https://img.shields.io/badge/REST-API-blue?style=for-the-badge)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI-85EA2D?style=for-the-badge\&logo=swagger)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

*A full-stack restaurant reservation platform built with Spring Boot, PostgreSQL, and a bilingual HTML/CSS/JS booking frontend.*

---

### ⭐ Streamline Restaurant Table Reservations with Ease

</div>

---

# 📖 Table of Contents

* [Overview](#-overview)
* [Features](#-features)
* [Tech Stack](#-tech-stack)
* [System Architecture](#-system-architecture)
* [Reservation Workflow](#-reservation-workflow)
* [Database Design](#-database-design)
* [REST API](#-rest-api)
* [Swagger Documentation](#-swagger-documentation)
* [Getting Started](#-getting-started)
* [Run the Application](#-run-the-application)
* [Project Structure](#-project-structure)
* [Screenshots](#-screenshots)
* [Roadmap](#-roadmap)
* [Concepts Demonstrated](#-concepts-demonstrated)
* [Contributing](#-contributing)
* [Author](#-author)

---

# 📌 Overview

The **Restaurant Reservation Management System** is a reservation platform built for **Ristorante Risotto** using **Spring Boot**, **PostgreSQL**, **Spring Data JPA / Hibernate**, and a vanilla **HTML/CSS/JavaScript** frontend.

Customers can check real-time table availability and book tables online through the web interface, while administrators manage tables and reservations through the **REST API** (interactive via **Swagger UI**).

---

# ✨ Features

## Customer (Web UI + API)

* Check real-time available tables by date, time, and guest count (`GET /api/tables/available`, default 120-minute hold, 30-minute minimum lead time in the booking widget)
* Select an available table (showing seating capacity and location)
* Submit a reservation with name, phone number, optional email, and optional special requests (`POST /api/reservations`)
* Automatic seat-capacity validation and double-booking conflict prevention (`409 Conflict` on overlapping slots)
* Instant booking confirmation (`CONFIRMED` status on creation)
* Responsive bilingual website (**DE / EN** switcher) with menu category tabs, photo gallery, and live opening-hours status

## Administrator (REST API & Swagger UI)

> **Note:** Administrative capabilities are currently exposed via the REST API and Swagger UI (there is no separate frontend admin dashboard page yet).

### Reservation Management
* **View all reservations**: `GET /api/reservations`
* **View reservation by ID**: `GET /api/reservations/{id}`
* **Filter reservations by date**: `GET /api/reservations/by-date?date=YYYY-MM-DDTHH:mm:ss` (returns non-cancelled reservations for that date, ordered by time)
* **Create reservations**: `POST /api/reservations`
* **Update reservation details & status**: `PUT /api/reservations/{id}` — modify customer info, duration, guest count, special requests, reservation time (with automatic conflict re-check), or status (`PENDING`, `CONFIRMED`, `CANCELLED`, `COMPLETED`)
* **Cancel reservations**: `DELETE /api/reservations/{id}` — soft-cancels the booking by setting `status` to `CANCELLED` (preserves record history instead of hard-deleting)

### Table Management
* **View all tables**: `GET /api/tables` (returns both active and deactivated tables)
* **View table by ID**: `GET /api/tables/{id}`
* **Add new tables**: `POST /api/tables` (name, seating capacity, and optional location such as `indoor`, `outdoor`, `private`)
* **Update table details**: `PUT /api/tables/{id}`
* **Deactivate tables (soft delete)**: `DELETE /api/tables/{id}` — sets `active = false` so the table is excluded from new availability searches without deleting historical reservations

---

# 🛠 Tech Stack

| Category          | Technology                               |
| ----------------- | ---------------------------------------- |
| Language          | Java 21                                  |
| Framework         | Spring Boot 3.2.5                        |
| Frontend          | HTML5, CSS3, Vanilla JavaScript (DE/EN)  |
| ORM               | Spring Data JPA / Hibernate              |
| Connection Pool   | HikariCP                                 |
| Database          | PostgreSQL                               |
| Validation        | Jakarta Validation                       |
| API Documentation | Springdoc OpenAPI / Swagger UI (`2.5.0`) |
| Testing           | JUnit 5 & Mockito (`spring-boot-starter-test`) |
| Build Tool        | Maven                                    |
| Version Control   | Git & GitHub                             |

---

# 🏗 System Architecture

```text
                     CUSTOMER / ADMIN
                            │
        ┌───────────────────┴───────────────────┐
        ▼                                       ▼
  Web Frontend                             Swagger UI /
  (index.html + reservation.js)            REST Client
        │                                       │
        └───────────────────┬───────────────────┘
                            │ HTTP REST Requests (/api/**)
                            ▼
                  Spring Boot REST API
        ┌───────────────────┼───────────────────┐
        ▼                   ▼                   ▼
  Controllers           Services         GlobalExceptionHandler
  (Reservation, Table)  (Conflict &      & Jakarta Validation
                         Availability)
                            │
                            ▼
                     Spring Data JPA
                            │
                            ▼
                   PostgreSQL Database
```

---

# 🔄 Reservation Workflow

```text
Customer opens web page (index.html)
    │
    ▼
Selects date, time & guest count (min 30 min ahead)
    │
    ▼
GET /api/tables/available?dateTime=...&guests=...&duration=120
    │
    ▼
TableService + TableRepository return active, non-overlapping tables
    │
    ▼
Customer picks a table & enters contact details
    │
    ▼
POST /api/reservations
    │
    ▼
ReservationService validates seat capacity & checks overlap (existsConflict)
    │
    ├── Conflict / Insufficient capacity ──▶ 409 Conflict (GlobalExceptionHandler)
    └── Valid ──▶ Saved with status = CONFIRMED ──▶ 201 Created + Confirmation UI
```

---

# 🗄 Database Design

The application uses two JPA entities mapped to PostgreSQL tables (`ddl-auto: update`):

```text
restaurant_tables (RestaurantTable)         reservations (Reservation)
+-----------------------------+             +-----------------------------------+
| id (PK)                     |<---+        | id (PK)                           |
| name (NOT NULL)             |    |        | customer_name (NOT NULL)          |
| capacity (NOT NULL, >= 1)   |    +--------| table_id (FK -> restaurant_tables)|
| location                    |     1 : N   | customer_phone (NOT NULL)         |
| active (boolean, def: true) |             | customer_email                    |
+-----------------------------+             | reservation_time (NOT NULL)       |
                                            | duration_minutes (def: 120)       |
                                            | guest_count (NOT NULL, >= 1)      |
                                            | special_requests                  |
                                            | status (PENDING/CONFIRMED/        |
                                            |         CANCELLED/COMPLETED)      |
                                            | created_at                        |
                                            | updated_at                        |
                                            +-----------------------------------+
```

---

# 📡 REST API

## Reservations (`/api/reservations`)

| Method   | Endpoint                                          | Access         | Description                                                                 |
| -------- | ------------------------------------------------- | -------------- | --------------------------------------------------------------------------- |
| `POST`   | `/api/reservations`                               | Customer/Admin | Create a new reservation (validates capacity & time overlaps; `201 Created`) |
| `GET`    | `/api/reservations`                               | Admin          | Get all reservations                                                        |
| `GET`    | `/api/reservations/{id}`                          | Customer/Admin | Get a single reservation by ID                                              |
| `GET`    | `/api/reservations/by-date?date={isoDateTime}`    | Admin          | Get non-cancelled reservations for a specific date                          |
| `PUT`    | `/api/reservations/{id}`                          | Admin          | Update reservation details or status (re-checks time conflicts on reschedule) |
| `DELETE` | `/api/reservations/{id}`                          | Admin          | Cancel a reservation (sets status to `CANCELLED`; `204 No Content`)         |

## Tables (`/api/tables`)

| Method   | Endpoint                                                               | Access         | Description                                                            |
| -------- | ---------------------------------------------------------------------- | -------------- | ---------------------------------------------------------------------- |
| `GET`    | `/api/tables`                                                          | Admin          | Get all tables                                                         |
| `GET`    | `/api/tables/{id}`                                                     | Admin          | Get a single table by ID                                               |
| `POST`   | `/api/tables`                                                          | Admin          | Add a new table (`201 Created`)                                        |
| `PUT`    | `/api/tables/{id}`                                                     | Admin          | Update an existing table                                               |
| `DELETE` | `/api/tables/{id}`                                                     | Admin          | Deactivate a table (`active = false`, soft delete; `204 No Content`)   |
| `GET`    | `/api/tables/available?dateTime={isoDateTime}&guests={n}&duration=120` | Customer/Admin | Find active, non-conflicting tables for a given slot and party size    |

---

# 📚 Swagger Documentation

Swagger UI is configured at:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON specification:

```text
http://localhost:8080/api-docs
```

---

# 🚀 Getting Started

## 1. Clone Repository

```bash
git clone https://github.com/Dhirajmerit/Restaurant-reservation-management-system.git
cd Restaurant-reservation-management-system
```

## 2. Configure PostgreSQL

Create the database:

```sql
CREATE DATABASE restaurant_db;
```

Database settings live in `Reservation system/reservation-system/src/main/resources/application.yml` and read credentials from environment variables or a local `.env` file (ignored by Git):

```yaml
spring:
  config:
    import: optional:file:.env[.properties],optional:file:../../.env[.properties]
  datasource:
    url: jdbc:postgresql://localhost:5432/restaurant_db
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD}
```

Copy `.env.example` to `.env` in the repository root (or inside `Reservation system/reservation-system/`) and set your PostgreSQL password:

```properties
DB_PASSWORD=your_postgres_password
```

---

# ▶ Run the Application

Run with Maven from the Spring Boot module directory:

```bash
cd "Reservation system/reservation-system"
mvn spring-boot:run
```

Run unit tests:

```bash
mvn test
```

Once running:
* **Web Application**: `http://localhost:8080`
* **Swagger UI (Admin & API testing)**: `http://localhost:8080/swagger-ui.html`

> **Demo Data:** With `app.demo.seed: true` in `application.yml` (enabled by default), starting the app against an empty database automatically seeds **7 sample tables** (`Table 1`–`Table 6` active across `indoor`/`terrace`/`private`, plus inactive `Table 7`) and **6 upcoming sample reservations** (`CONFIRMED`, `PENDING`, and `CANCELLED`) starting tomorrow. Set `app.demo.seed: false` to disable automatic seeding.

---

# 📂 Project Structure

```text
Restaurant_Reservation_system/
├── .env.example
├── .gitignore
├── README.md
├── project-diagrams/
│   ├── architecture.svg
│   ├── booking-flow.svg
│   └── data-model.svg
└── Reservation system/
    └── reservation-system/
        ├── INTEGRATION_GUIDE.md
        ├── pom.xml
        └── src/
            ├── main/
            │   ├── java/com/restaurant/reservation/
            │   │   ├── ReservationApplication.java
            │   │   ├── config/
            │   │   │   ├── CorsConfig.java
            │   │   │   └── DemoDataSeeder.java
            │   │   ├── controller/
            │   │   │   ├── ReservationController.java
            │   │   │   └── TableController.java
            │   │   ├── dto/
            │   │   │   ├── ReservationDTOs.java
            │   │   │   └── TableDTOs.java
            │   │   ├── entity/
            │   │   │   ├── Reservation.java
            │   │   │   ├── ReservationStatus.java
            │   │   │   └── RestaurantTable.java
            │   │   ├── exception/
            │   │   │   ├── GlobalExceptionHandler.java
            │   │   │   ├── ResourceNotFoundException.java
            │   │   │   └── TableNotAvailableException.java
            │   │   ├── repository/
            │   │   │   ├── ReservationRepository.java
            │   │   │   └── TableRepository.java
            │   │   └── service/
            │   │       ├── ReservationService.java
            │   │       └── TableService.java
            │   └── resources/
            │       ├── application.yml
            │       └── static/
            │           ├── index.html
            │           ├── reservation.js
            │           ├── script.js
            │           ├── styles.css
            │           └── images/
            └── test/
                └── java/com/restaurant/reservation/
                    └── ReservationServiceTest.java
```

---

# 📸 Screenshots


<img width="1917" height="972" alt="Screenshot 2026-06-29 154907" src="https://github.com/user-attachments/assets/c81457d2-4f9d-403d-98fc-52d59e79a011" />

<img width="1917" height="968" alt="image" src="https://github.com/user-attachments/assets/6647eabd-03db-47e6-a2ff-90ab6291dc02" />

<img width="1917" height="972" alt="image" src="https://github.com/user-attachments/assets/7a746ef6-c54a-48bc-86d5-1f4511dc1e42" />


---

# 🎯 Roadmap

* Admin Web Dashboard UI
* Authentication (JWT) & Role-Based Authorization
* Email Confirmation & SMS Notifications
* Online Payments
* QR Code Check-In
* Restaurant Analytics
* Waitlist Management
* Google Calendar Integration
* Multi-Branch Support

---

# 💡 Concepts Demonstrated

* RESTful API Design
* Spring Boot
* MVC Architecture
* Dependency Injection
* DTO Pattern
* Repository Pattern
* Global Exception Handling (`@RestControllerAdvice`)
* Input & Business Rule Validation (Capacity & Overlap Detection)
* Soft Delete / Soft Cancel Patterns
* PostgreSQL Integration
* Hibernate / JPA ORM
* Swagger / OpenAPI Documentation
* Unit Testing with JUnit 5 & Mockito
* Maven Build Management

---

# 🤝 Contributing

Contributions are welcome.

1. Fork the repository

2. Create a feature branch

```bash
git checkout -b feature/NewFeature
```

3. Commit your changes

```bash
git commit -m "Added New Feature"
```

4. Push

```bash
git push origin feature/NewFeature
```

5. Open a Pull Request

---

# 👨‍💻 Author

## Dhiraj Patil

**Java Full Stack Developer**

GitHub

https://github.com/Dhirajmerit

---

# ⭐ Show Your Support

If you found this project useful,

⭐ Star the repository

🍴 Fork it

🛠 Contribute

📢 Share it with others

---

<div align="center">

### Made with ❤️ using Spring Boot & PostgreSQL

</div>
