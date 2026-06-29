# 🍽️ Restaurant Reservation Management System

<div align="center">

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge\&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?style=for-the-badge\&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-336791?style=for-the-badge\&logo=postgresql)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge\&logo=apachemaven)
![REST API](https://img.shields.io/badge/REST-API-blue?style=for-the-badge)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI-85EA2D?style=for-the-badge\&logo=swagger)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

*A modern full-stack restaurant reservation platform built with Spring Boot and PostgreSQL.*

---

### ⭐ Streamline Restaurant Table Reservations with Ease

</div>

---

# 📖 Table of Contents

* Overview
* Features
* Tech Stack
* Architecture
* System Workflow
* Database Design
* API Endpoints
* Installation
* Running the Project
* Screenshots
* Project Structure
* Future Improvements
* Contributing
* Author

---

# 📌 Overview

The **Restaurant Reservation Management System** is a complete reservation platform designed to simplify restaurant booking operations.

Customers can reserve tables online while administrators efficiently manage reservations through a centralized backend.

The project demonstrates modern backend development using **Spring Boot**, **REST APIs**, **PostgreSQL**, and **JPA/Hibernate** following industry best practices.

---

# ✨ Features

## Customer

* Reserve restaurant tables
* Select reservation date & time
* Choose guest count
* Add special requests
* Responsive interface
* Real-time reservation submission

## Administrator

* View all reservations
* Add reservations
* Update reservation details
* Cancel reservations
* Manage reservation status
* Search reservations
* Reservation dashboard

---

# 🛠 Tech Stack

| Category          | Technology                  |
| ----------------- | --------------------------- |
| Language          | Java 21                     |
| Framework         | Spring Boot 3               |
| ORM               | Spring Data JPA / Hibernate |
| Database          | PostgreSQL                  |
| Validation        | Jakarta Validation          |
| API Documentation | Swagger OpenAPI             |
| Build Tool        | Maven                       |
| Version Control   | Git & GitHub                |

---

# 🏗 System Architecture

```text
                     CUSTOMER

                         │
                         ▼

              Frontend (HTML/CSS/JS)

                         │
                HTTP REST Requests

                         ▼

              Spring Boot REST API

      ┌──────────────┬──────────────┐
      │              │              │
      ▼              ▼              ▼

 Controllers     Services     Validation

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
Customer

    │

    ▼

Fill Reservation Form

    │

    ▼

Frontend Validation

    │

    ▼

REST API Request

    │

    ▼

Reservation Controller

    │

    ▼

Reservation Service

    │

    ▼

Database Validation

    │

    ▼

Save Reservation

    │

    ▼

Success Response

    │

    ▼

Reservation Confirmed
```

---

# 🗄 Database Flow

```text
Reservation

+------------------------+

Reservation ID

Customer Name

Email

Phone Number

Reservation Date

Reservation Time

Guests

Special Request

Status

Created At

Updated At

+------------------------+
```

---

# 📡 REST API

| Method | Endpoint                 | Description           |
| ------ | ------------------------ | --------------------- |
| GET    | `/api/reservations`      | Get all reservations  |
| GET    | `/api/reservations/{id}` | Get reservation by ID |
| POST   | `/api/reservations`      | Create reservation    |
| PUT    | `/api/reservations/{id}` | Update reservation    |
| DELETE | `/api/reservations/{id}` | Delete reservation    |

---

# 📚 Swagger Documentation

```
http://localhost:8080/swagger-ui/index.html
```

---

# 🚀 Getting Started

## Clone Repository

```bash
git clone https://github.com/Dhirajmerit/Restaurant-reservation-management-system.git
```

```bash
cd Restaurant-reservation-management-system
```

---

## Configure PostgreSQL

Create a database

```sql
CREATE DATABASE restaurantdb;
```

Update

```
src/main/resources/application.properties
```

Example

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/restaurantdb

spring.datasource.username=postgres

spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
```

---

# ▶ Run the Application

Using Maven

```bash
mvn spring-boot:run
```

Application

```
http://localhost:8080
```

---

# 📂 Project Structure

```text
Restaurant-reservation-management-system

│

├── src

│   ├── main

│   │   ├── java

│   │   │

│   │   ├── controller

│   │   ├── service

│   │   ├── repository

│   │   ├── entity

│   │   ├── dto

│   │   ├── config

│   │   ├── exception

│   │

│   └── resources

│       ├── application.properties

│

├── pom.xml

└── README.md
```

---

# 📸 Screenshots

> Replace these placeholders with your application screenshots.

<img width="1917" height="972" alt="Screenshot 2026-06-29 154907" src="https://github.com/user-attachments/assets/c81457d2-4f9d-403d-98fc-52d59e79a011" />

<img width="1917" height="968" alt="image" src="https://github.com/user-attachments/assets/6647eabd-03db-47e6-a2ff-90ab6291dc02" />

<img width="1917" height="972" alt="image" src="https://github.com/user-attachments/assets/7a746ef6-c54a-48bc-86d5-1f4511dc1e42" />


---

# 🎯 Roadmap

* Authentication (JWT)
* Role-Based Authorization
* Email Confirmation
* SMS Notifications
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
* Exception Handling
* Validation
* PostgreSQL Integration
* Hibernate ORM
* Swagger Documentation
* CRUD Operations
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
