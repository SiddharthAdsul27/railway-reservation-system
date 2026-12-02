# 🚆 Railway Reservation System

A scalable, backend-focused railway reservation system built using **Java, Spring Boot, PostgreSQL, and Redis**. The project aims to simulate real-world railway booking operations, including train search, segment-based seat availability, reservations, payments, cancellations, waitlists, and high-concurrency Tatkal bookings.

The primary focus is on building a reliable and scalable REST API while addressing real-world backend engineering challenges such as **concurrent seat booking, distributed locking, transaction management, idempotency, and fault tolerance**.

---

## 🎯 Project Objectives

- Build a robust REST API for railway reservations.
- Implement JWT-based authentication and authorization.
- Support train search between stations for a specified journey date.
- Implement segment-based seat availability to support overlapping journeys.
- Prevent double bookings under concurrent requests.
- Integrate Redis-based temporary seat locking.
- Implement a booking lifecycle with payment processing and refunds.
- Support waiting lists and automatic seat allocation after cancellations.
- Simulate Tatkal booking traffic and evaluate system performance.
- Containerize the application and establish a CI/CD pipeline.

---

## 🛠️ Tech Stack

| Category | Technologies |
|---|---|
| Language | Java |
| Backend Framework | Spring Boot |
| ORM | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Cache & Distributed Locking | Redis |
| Security | Spring Security, JWT |
| Database Migrations | Flyway |
| Testing | JUnit 5, Mockito, Testcontainers |
| API Documentation | Swagger / OpenAPI |
| Load Testing | k6 / JMeter |
| Containerization | Docker, Docker Compose |
| CI/CD | GitHub Actions |
| Monitoring | Prometheus, Grafana |

---


### Core Components

- **Authentication Service:** Handles registration, login, JWT generation, and authorization.
- **Train Service:** Manages trains, stations, routes, and train search.
- **Availability Service:** Calculates seat availability for specific journey segments.
- **Booking Service:** Handles reservations, PNR generation, passenger details, and booking lifecycle.
- **Seat Locking Service:** Temporarily reserves seats using Redis TTL-based locks.
- **Payment Service:** Simulates payment processing, callbacks, refunds, and idempotency.
- **Waitlist Service:** Manages waiting-list passengers and automatic promotion.
- **Notification/Event Service:** Handles booking-related events and status updates.

---

## 👨‍💻 Author

**Siddharth Adsul**

B.Tech — Engineering and Computational Mechanics  
Motilal Nehru National Institute of Technology Allahabad

---

*Built as a hands-on backend engineering project to explore scalable systems, concurrency, and production-oriented application development.*