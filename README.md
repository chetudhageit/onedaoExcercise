# onedaoExcercise

Spring Boot 4 / Java 21 REST API: JWT authentication with OTP verification, country-restricted sign-up,
in-memory users, and product CRUD stored in PostgreSQL.

## Run
```bash
# PostgreSQL (create database "onedao"; override DB_URL / DB_USERNAME / DB_PASSWORD as needed)
./mvnw spring-boot:run
# Without PostgreSQL (in-memory H2)
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```
Requires JDK 21 (`JAVA_HOME` must point to it).

## Endpoints
| Method | Path | Auth | Description |
|---|---|---|---|
| POST | /api/auth/signup | – | Register `{username, email, password, userType}`; returns OTP (dev mode) |
| POST | /api/auth/verify-otp | – | `{username, otp}` → activates account, returns JWT |
| POST | /api/auth/resend-otp | – | `{username}` |
| POST | /api/auth/login | – | `{username (or email), password}` → JWT |
| GET | /api/users/me | JWT | Current user |
| GET | /api/dashboard | JWT | User + product statistics |
| GET | /api/products?search=&page=&size=&sort= | JWT | List products (paged) |
| GET | /api/products/{id} | JWT | Get product |
| POST | /api/products | JWT | Create `{name, description, price, quantity}` |
| PUT | /api/products/{id} | JWT | Update |
| DELETE | /api/products/{id} | JWT (ADMIN) | Delete |

Send the token as `Authorization: Bearer <token>`.

## Sign-up validation
- **Username**: 4–20 chars, starts with a letter, letters/digits/underscore, unique (case-insensitive)
- **Email**: valid format, max 100 chars, unique
- **Password**: 8–64 chars, no spaces, upper + lower + digit + special char, must not contain the username
- **User type**: `ADMIN` or `USER`
- **Country**: resolved from client IP (ip-api.com); sign-up blocked for `app.geo.blocked-countries`
  (default SY, AF, IR, KP, CU). Lookup failure → 503 (fail closed). Local IPs use `app.geo.fallback-country`.

Errors are returned as JSON: `{timestamp, status, error, message, path, fieldErrors}`.
