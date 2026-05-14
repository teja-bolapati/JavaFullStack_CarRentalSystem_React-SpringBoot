# LuxDrive Car Rental System

Full-stack car rental application for the problem statement:

- React frontend with premium fleet browsing, availability check, booking flow, login/register, customer booking history, and admin dashboard.
- Spring Boot REST API with JPA entities for users, sessions, cars, and bookings.
- MySQL database support for MySQL Workbench, with automatic table creation and seeded demo data.

## Demo Accounts

| Role | Email | Password |
| --- | --- | --- |
| Customer | `user@luxdrive.com` | `User@123` |
| Admin | `admin@luxdrive.com` | `Admin@123` |

## MySQL Workbench Setup

1. Open MySQL Workbench and run:

```sql
CREATE DATABASE IF NOT EXISTS luxdrive_rental;
```

2. This machine's MySQL service is listening on port `3308`, so the backend defaults to:

```text
jdbc:mysql://localhost:3308/luxdrive_rental
```

Update the backend database credentials if your MySQL user is not `root` with an empty password:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

If your Workbench connection uses another port, set `DB_URL` too:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/luxdrive_rental?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
```

The backend uses `spring.jpa.hibernate.ddl-auto=update`, so Spring Boot creates and updates the tables automatically when it starts.

## Run The Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend URL: `http://localhost:8080`

For UI demos before entering your MySQL password, run the optional in-memory profile:

```powershell
cd backend
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo
```

## Run The Frontend

Open a second terminal:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Frontend URL: `http://localhost:5173`

## Main API Routes

- `POST /api/auth/login`
- `POST /api/auth/register`
- `GET /api/cars?pickupDate=YYYY-MM-DD&returnDate=YYYY-MM-DD`
- `GET /api/cars/{id}/availability`
- `POST /api/bookings`
- `GET /api/bookings/me`
- `GET /api/admin/stats`
- `GET /api/admin/bookings`
- `PATCH /api/admin/bookings/{id}/status`
- `POST /api/admin/cars`

## Verified

```powershell
cd backend
.\mvnw.cmd test

cd ..\frontend
npm.cmd run build
```
