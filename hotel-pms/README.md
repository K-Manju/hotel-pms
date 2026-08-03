# 🏨 Hotel Property Management System (PMS)

An enterprise-grade backend for managing hotel operations — reservations, rooms, guests,
check-in/check-out, billing, and reporting — built with **Java 8, Spring Boot, Spring
Security (JWT), Spring Data JPA/Hibernate, and MySQL**.

## ✨ Features

- **JWT Authentication & Role-Based Access Control (RBAC)** — `ROLE_ADMIN`, `ROLE_MANAGER`, `ROLE_RECEPTIONIST`
- **Room Management** — CRUD, availability search by date range
- **Guest Management** — CRUD, search by name/email
- **Reservation Workflow** — book → check-in → check-out → auto-generate invoice, cancel
- **Billing & Payments** — auto-calculated charges + tax, additional charges, partial/full payments
- **Reporting** — occupancy rate, revenue collected/outstanding
- **Global exception handling** with clean JSON error responses
- **Swagger / OpenAPI** docs at `/swagger-ui.html`
- Runs out-of-the-box with an **in-memory H2 database** (`dev` profile) — no DB setup required to try it. Switch to MySQL for production.

## 🧱 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 8 |
| Framework | Spring Boot 2.7 |
| Security | Spring Security + JJWT (JWT) |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL (prod), H2 (dev/testing) |
| Build | Maven |
| Docs | springdoc-openapi (Swagger UI) |

## 📂 Project Structure

```
src/main/java/com/hotelpms
 ├── config/          # Security, JWT filter/util, DataSeeder
 ├── controller/       # REST controllers
 ├── dto/               # Request/response DTOs
 ├── entity/            # JPA entities (User, Room, Guest, Reservation, Invoice, Payment...)
 ├── exception/        # Custom exceptions + @RestControllerAdvice
 ├── repository/       # Spring Data JPA repositories
 └── service / service.impl   # Business logic
```

## 🚀 Getting Started

### Prerequisites
- JDK 8+
- Maven 3.6+
- MySQL 8 (only needed if you switch off the `dev`/H2 profile)

### Run locally (H2 in-memory, zero config)
```bash
mvn spring-boot:run
```
The app starts on `http://localhost:8080` using the `dev` profile (H2 database), defined in
`application.yml` (`spring.profiles.active: dev`).

A default admin user is auto-created on first boot:
```
username: admin
password: Admin@123
```
**Change or remove this in production** (see `DataSeeder.java`).

### Run with MySQL
1. Create a database (or let `createDatabaseIfNotExist=true` do it for you).
2. Set env vars (or edit `application.yml` directly):
   ```bash
   export DB_USERNAME=root
   export DB_PASSWORD=yourpassword
   export JWT_SECRET=your-long-random-secret
   ```
3. Remove/override the active profile so MySQL settings in `application.yml` are used:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=prod
   ```
   (or simply delete the `dev` profile block / set `spring.profiles.active` to blank)

### Build a jar
```bash
mvn clean package
java -jar target/hotel-pms.jar
```

## 🔐 Authentication

1. **Register** (or use the seeded `admin` account):
   ```http
   POST /api/auth/register
   {
     "username": "reception1",
     "password": "Pass@123",
     "email": "reception1@hotel.com",
     "fullName": "Front Desk Staff",
     "role": "ROLE_RECEPTIONIST"
   }
   ```
2. **Login** to get a JWT:
   ```http
   POST /api/auth/login
   { "username": "admin", "password": "Admin@123" }
   ```
   Response:
   ```json
   { "token": "eyJhbGciOi...", "tokenType": "Bearer", "username": "admin", "role": "ROLE_ADMIN" }
   ```
3. Send the token on every subsequent request:
   ```
   Authorization: Bearer eyJhbGciOi...
   ```

## 📘 Key API Endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new staff user |
| POST | `/api/auth/login` | Public | Login, get JWT |
| GET | `/api/rooms` | Public | List all rooms |
| GET | `/api/rooms/available?checkIn=&checkOut=` | Public | Search available rooms |
| POST | `/api/rooms` | ADMIN, MANAGER | Create room |
| PUT | `/api/rooms/{id}` | ADMIN, MANAGER | Update room |
| DELETE | `/api/rooms/{id}` | ADMIN | Delete room |
| POST | `/api/guests` | Authenticated | Register guest |
| GET | `/api/guests?search=` | Authenticated | Search guests |
| POST | `/api/reservations` | Authenticated | Book a room |
| POST | `/api/reservations/{id}/check-in` | Authenticated | Check-in |
| POST | `/api/reservations/{id}/check-out` | Authenticated | Check-out (generates invoice) |
| POST | `/api/reservations/{id}/cancel` | Authenticated | Cancel booking |
| GET | `/api/invoices/{id}` | Authenticated | Get invoice |
| POST | `/api/invoices/{id}/charges` | Authenticated | Add extra charges (mini-bar, laundry...) |
| POST | `/api/invoices/{id}/payments` | Authenticated | Record a payment |
| GET | `/api/reports/occupancy` | ADMIN, MANAGER | Occupancy report |
| GET | `/api/reports/revenue` | ADMIN, MANAGER | Revenue report |

Full interactive docs: `http://localhost:8080/swagger-ui.html`

## 🗺️ Typical Flow

```
1. POST /api/auth/login              -> get JWT
2. POST /api/rooms                   -> add rooms (ADMIN/MANAGER)
3. POST /api/guests                  -> register a guest
4. POST /api/reservations            -> book a room for date range
5. POST /api/reservations/{id}/check-in
6. POST /api/reservations/{id}/check-out   -> invoice auto-generated
7. POST /api/invoices/{id}/payments  -> settle the bill
```

## 🧪 Testing

```bash
mvn test
```

## 📄 License

MIT — free to use for learning, portfolio, or as a starting point for real projects.

---

Built by **Manju K** — Java Backend Developer.
📧 manju07021@gmail.com · 🔗 [LinkedIn](https://linkedin.com/in/manju-k-)
