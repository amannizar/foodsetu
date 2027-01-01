# FoodSetu — Surplus Food Rescue Platform

**Hotels, hostels and PGs post surplus cooked food. Verified NGOs nearby claim it and collect it before it expires, using a 6-digit pickup code to confirm handover.**

<!-- Add screenshots here after deployment: home page, browse page, claim success -->
<!-- ![Browse page](docs/browse.png) -->

**Live demo:** https://foodsetu-black.vercel.app  
_(Free-tier hosting: the backend sleeps when idle, so the first load can take ~50 seconds to wake up.)_
**Demo accounts** (password for all: `demo123`):

| Role | Email |
|---|---|
| Donor (Sunrise Hostel) | `donor@demo.com` |
| Receiver / NGO (Annapurna Trust, pre-verified) | `ngo@demo.com` |
| Admin | `admin@demo.com` |

The seeded claimed listing ("Pongal + Vada") can be verified by the donor with pickup code `123456`.

---

## The problem

In Bengaluru, hostels, PGs, hotels and marriage halls throw away large quantities of cooked food every day, while NGOs a few kilometres away struggle to arrange meals. The food is fine — the problem is timing and coordination. Cooked food has a safe window of only a few hours, so by the time someone finds a receiver through phone calls and WhatsApp forwards, it is too late. FoodSetu fixes the coordination: donors post surplus food with an expiry time, verified receivers nearby claim it, and a pickup code confirms the handover.

## Features

- **Role-based accounts** — DONOR, RECEIVER (NGO) and ADMIN, with JWT authentication and BCrypt password hashing
- **Admin verification gate** — receivers can browse immediately but can claim only after an admin verifies their organisation
- **Surplus listings** — food name, veg/non-veg/egg, servings, prepared-at and expiry times, pickup area/address, note
- **Browse with filters** — area, food type, minimum servings; sorted by expiry (most urgent first); paginated; live expiry countdown in the UI
- **Race-safe claiming** — a listing can be claimed exactly once, enforced by an atomic conditional SQL update; concurrent claimants get HTTP 409
- **Pickup-code handover** — 6-digit code shown to the receiver once, stored only as a SHA-256 hash, max 5 wrong attempts
- **Cancel flows** — donor cancels an unclaimed listing; receiver releases a claim and the listing returns to AVAILABLE (or EXPIRED if past expiry)
- **Expiry scheduler** — a `@Scheduled` job every 5 minutes expires listings (and active claims) past their safe window
- **Privacy by design** — donor phone number is revealed only after a successful claim; browse/detail DTOs have no phone field
- **Impact dashboards** — public stats on the home page, personal totals for donors/receivers, admin panel
- **Seeded demo data** — relative expiry times, so the demo always looks alive
- **Clean API errors** — every error is `{ "error": "...", "status": 409 }` with correct HTTP codes (201/400/401/403/404/409)

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.3, Spring Web, Spring Data JPA (Hibernate), Spring Security + JWT (jjwt), Bean Validation, Maven |
| Database | MySQL 8 |
| Frontend | React 18 (Vite), React Router, Axios, hand-written CSS (mobile-first) |
| Tests | JUnit 5 + Mockito (ClaimService unit tests) |

## Architecture

```
┌────────────────────┐   HTTPS / JSON    ┌──────────────────────────────┐
│  React (Vite)      │ ────────────────► │  Spring Boot REST API        │
│  - pages/components│  Authorization:   │  Controller → Service →      │
│  - AuthContext     │  Bearer <JWT>     │  Repository (Spring Data JPA)│
│  - Axios interceptor│ ◄──────────────── │  + JwtFilter, @Scheduled job │
└────────────────────┘                   └──────────────┬───────────────┘
                                                        │ JDBC
                                                 ┌──────▼───────┐
                                                 │   MySQL 8    │
                                                 │ users        │
                                                 │ food_listings│
                                                 │ claims       │
                                                 └──────────────┘
```

Backend package layout (`com.aman.foodsetu`): `config` (security, JWT filter, CORS), `controller` (thin HTTP layer), `service` (all business rules), `repository` (Spring Data JPA), `entity`, `dto` (request/response shapes — entities are never exposed directly), `exception` (global handler), `util` (JWT, pickup codes).

Frontend layout: `src/api` (Axios instance + per-resource calls), `src/context/AuthContext.jsx`, `src/components`, `src/pages`.

### Listing status flow

```
                 claim                pickup code verified
  AVAILABLE  ───────────►  CLAIMED  ─────────────────────►  PICKED_UP
      │                       │
      │ donor cancels         │ receiver cancels (not expired)
      ▼                       ▼
  CANCELLED               AVAILABLE (again)
      │                       │
      └──── expiry passes ────┴────►  EXPIRED   (scheduler, every 5 min)
```

## Database schema

Three tables (created by Hibernate from the entities; `ddl-auto=update`):

- **users** — `id, name, email (unique), password_hash (BCrypt), phone, role (DONOR/RECEIVER/ADMIN), organisation, area, verified, created_at`
- **food_listings** — `id, donor_id (FK), food_name, food_type (VEG/NON_VEG/EGG), servings, prepared_at, expires_at, pickup_area, pickup_address, note, status (AVAILABLE/CLAIMED/PICKED_UP/EXPIRED/CANCELLED), version (optimistic locking), created_at, updated_at`, composite index `(status, pickup_area, expires_at)` matching the browse query
- **claims** — `id, listing_id (FK), receiver_id (FK), pickup_code_hash (SHA-256), code_attempts, status (ACTIVE/COMPLETED/CANCELLED/EXPIRED), claimed_at, completed_at`

Claims are a separate table because a listing can be claimed, cancelled and claimed again — history matters. Rows are never hard-deleted; cancellation/expiry are statuses.

## API

Base path `/api/v1`. Authenticated requests send `Authorization: Bearer <JWT>`.

| Method | Endpoint | Who | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Register as DONOR or RECEIVER → 201 + JWT |
| POST | `/auth/login` | Public | Login → JWT + profile |
| GET | `/auth/me` | Logged in | Current user profile |
| POST | `/listings` | DONOR | Create listing → 201 |
| GET | `/listings?area=&type=&minServings=&page=&size=` | Public | Browse AVAILABLE, expiry-soonest first, paginated |
| GET | `/listings/{id}` | Public | Listing detail (no donor phone) |
| PUT | `/listings/{id}` | Owner donor | Edit while AVAILABLE |
| DELETE | `/listings/{id}` | Owner donor | Cancel listing (soft delete) |
| GET | `/listings/mine` | DONOR | Own listings + active claim info |
| POST | `/listings/{id}/claim` | Verified RECEIVER | Claim → 201 + pickup code (once) + donor phone; 409 if already claimed |
| POST | `/claims/{id}/verify-pickup` | Owner donor | Body `{ "code": "123456" }` → PICKED_UP |
| POST | `/claims/{id}/cancel` | Claiming receiver | Release claim |
| GET | `/claims/mine` | RECEIVER | Own claims (codes never re-shown) |
| GET | `/admin/receivers/pending` | ADMIN | Receivers awaiting verification |
| POST | `/admin/receivers/{id}/verify` | ADMIN | Approve a receiver |
| GET | `/stats/public` | Public | Platform impact totals |
| GET | `/stats/me` | Logged in | Personal impact totals |

## Key design decisions

1. **Atomic conditional update prevents double-claims.** Claiming runs one SQL statement — `UPDATE food_listings SET status='CLAIMED' WHERE id=? AND status='AVAILABLE'` — inside a transaction. If two NGOs claim in the same second, the database lets exactly one update change the row; the other changes 0 rows and gets HTTP 409. A Java-side "if available, then save" check would let both through. (The `version` column also enables JPA optimistic locking as a second line of defence.)
2. **Pickup codes are hashed, shown once, attempt-limited.** Only the SHA-256 hash is stored; the plain code exists only in the claim response. Five wrong attempts lock verification.
3. **Phone privacy via DTOs.** `ListingResponse` has no phone field at all, so it cannot leak. The number appears only in `ClaimResponse`, after a successful claim.
4. **Verification gate for receivers.** Anyone can register, but claiming requires `verified = true`, set by an admin. This stops random accounts from taking food meant for real NGOs.
5. **Stateless JWT auth.** No server sessions; the token carries email + role, signed with a key derived from the `JWT_SECRET` environment variable. Passwords are BCrypt-hashed; login returns the same error for unknown email and wrong password.
6. **Scheduled expiry, soft deletes.** A job every 5 minutes bulk-expires listings/claims past their window. Nothing is hard-deleted, so history and stats stay truthful.
7. **Secrets from environment variables only.** DB credentials, JWT secret and CORS origins are env vars (see `backend/.env.example`); `.env` is git-ignored.
8. **Seed data with relative times.** Demo listings expire relative to startup, so countdowns always look alive for anyone opening the demo.

## Run locally

Prerequisites: Java 21, Maven, MySQL 8, Node 18+.

### 1. Database

Create an empty database (the app creates tables and seed data itself):

```sql
CREATE DATABASE foodsetu;
```

### 2. Backend

```bash
cd backend
# set environment variables (see .env.example), for example:
export DB_URL="jdbc:mysql://localhost:3306/foodsetu?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=a-long-random-secret-at-least-32-characters
export CORS_ALLOWED_ORIGINS=http://localhost:5173

mvn spring-boot:run
# API on http://localhost:8080/api/v1
```

### 3. Frontend

```bash
cd frontend
cp .env.example .env   # VITE_API_BASE_URL=http://localhost:8080/api/v1
npm install
npm run dev
# App on http://localhost:5173
```

### 4. Tests

```bash
cd backend
mvn test   # ClaimService unit tests (Mockito, no database needed)
```

## Deployment (Render + Vercel + TiDB Cloud)

Live deployment: frontend on Vercel, backend Docker service on Render, MySQL-compatible database on TiDB Cloud Starter (free).

1. **MySQL on TiDB Cloud** (Starter, free): create a cluster and a `foodsetu` database, note host/port/username/password. Build the JDBC URL:
   `jdbc:mysql://<host>:4000/foodsetu?useSSL=true&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata`
2. **Backend on Render**: use the `render.yaml` Blueprint in this repo (Docker runtime, root directory `backend`, `backend/Dockerfile`). Environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (long random), `CORS_ALLOWED_ORIGINS=https://<your-frontend>.vercel.app`. Render sets `PORT` automatically; the app already reads it.
3. **Frontend on Vercel**: import the repo, root directory `frontend`, framework preset Vite. Environment variable `VITE_API_BASE_URL=https://<your-backend>.onrender.com/api/v1`.
4. **Verify**: open the frontend in an incognito window, log in with the demo accounts, post → claim → verify pickup. Note Render's free tier sleeps when idle; the first request can take ~50 seconds (the UI shows a "server may be waking up" message).

## Future improvements

- Email/SMS notifications on claim and before expiry
- Photo upload for listings (Cloudinary)
- Map view with distance calculation (Haversine)
- Receiver ratings and donor leaderboard
- Flyway database migrations instead of `ddl-auto=update`
- Refresh tokens and password reset

---

Built by Aman Nizar M P — Java Full Stack fresher, Bengaluru.
