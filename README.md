# Movie Ticket Booking System

A starter full-stack MVP built with React + Vite, Java 21 + Spring Boot 3.3.6, Spring Data JPA, Spring Security password hashing, and PostgreSQL.

## Features of The Project
- User registration and login (demo token/session response; password hashes stored with BCrypt)
- Browse/search movies
- Browse theatres, choose show dates and timings, and book shows
- View seats for a show
- Book multiple seats with transactional availability checks
- View the logged-in user's bookings
- Simulated payment confirmation (no real money/payment gateway)



## Required Tech stack
- Java 21 or above
- Maven 3.9+
- Node.js 20+
- PostgreSQL 15+

## 1. Database
Create a PostgreSQL database:
```sql
CREATE DATABASE movie_booking;
```
Update credentials in `backend/src/main/resources/application.properties` if needed.

## 2. Run backend
```bash
cd backend
mvn spring-boot:run
```
Backend: http://localhost:8080

On first start, Hibernate creates tables and a small sample catalogue is seeded.

## 3. Run frontend
Open another terminal:
```bash
cd frontend
npm install
npm run dev
```
Frontend: http://localhost:5173

## Demo flow
1. Register an account.
2. Sign in.
3. Select a movie, show and seats.
4. Book seats. Payment is simulated and marked PAID.

## Important notes
- This is a learning/MVP project, not production-ready.
- Authentication uses a simple bearer token placeholder for demonstrating the flow. Replace it with JWT and enforce authorization before deployment.
- Payment is simulated; no card details are collected.
- For production seat inventory, use database row locking or an atomic reservation strategy, expiry/hold logic, idempotency, and integration tests.
- Do not commit real passwords, API keys, or database credentials.
