# 🛡️ API Key Sentinel – Smart API Key Expiration & Notification Management System

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Security](https://img.shields.io/badge/Spring%20Security-6-blue.svg)](https://spring.io/projects/spring-security)
[![Database](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Flyway](https://img.shields.io/badge/Flyway-Migrations-red.svg)](https://flywaydb.org/)
[![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-purple.svg)](https://getbootstrap.com/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

---

## 1. Problem Statement

Modern software applications rely heavily on external cloud APIs, such as payment processors (Stripe, Razorpay), artificial intelligence services (OpenAI, Anthropic), mapping engines (Google Maps), and authentication providers (GitHub, Auth0). Each API key is subject to expiration schedules, subscription renewals, or periodic security rotations.

Managing these deadlines manually using spreadsheets or calendar reminders often results in forgotten renewals. When an API key expires unexpectedly in production, critical business workflows halt instantly, causing service downtime, revenue loss, and user dissatisfaction.

**API Key Sentinel** is an enterprise-grade, centralized web application built to eliminate unexpected key expirations. It provides continuous background expiration monitoring, dynamic status classification, zero-duplicate email alerts, full lifecycle renewal auditing, and multi-tenant organization collaboration.

---

## 2. System Architecture

API Key Sentinel follows a **Clean Layered Architecture** separating presentation, business orchestration, and persistence:

```
┌────────────────────────────────────────────────────────┐
│     Client Web UI (HTML5 + CSS3 + Bootstrap 5 + JS)    │
└──────────────────────────┬─────────────────────────────┘
                           │ HTTP REST (JSON) + CSRF Header
┌──────────────────────────▼─────────────────────────────┐
│ Controller Layer (REST Endpoints, Jakarta Validations) │
├────────────────────────────────────────────────────────┤
│ Service Layer (Business Workflows, Renewal Lifecycle)  │
├────────────────────────────────────────────────────────┤
│ Security Layer (Spring Security, Session, BCrypt)      │
├────────────────────────────────────────────────────────┤
│ Expiration Engine & Scheduler (Cron 9:00 AM IST)       │
├────────────────────────────────────────────────────────┤
│ Repository Layer (Spring Data JPA / Hibernate 6)       │
├────────────────────────────────────────────────────────┤
│ Database Layer (MySQL 8 + Flyway Schema Migrations)    │
└────────────────────────────────────────────────────────┘
```

---

## 3. Database Design & Entity Relationship Diagram

The database uses relational normalization and is automatically created and maintained via Flyway migration scripts located in `src/main/resources/db/migration/`.

```mermaid
erDiagram
    USERS ||--o{ ORGANIZATIONS : "creates"
    USERS ||--o{ ORGANIZATION_MEMBERS : "belongs to"
    ORGANIZATIONS ||--o{ ORGANIZATION_MEMBERS : "contains"
    USERS ||--o{ API_KEYS : "owns"
    ORGANIZATIONS ||--o{ API_KEYS : "manages"
    USERS ||--|| NOTIFICATION_PREFERENCES : "has"
    API_KEYS ||--o{ NOTIFICATION_HISTORY : "triggers"
    API_KEYS ||--o{ RENEWAL_HISTORY : "has"
    USERS ||--o{ RENEWAL_HISTORY : "renews"

    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password
        varchar full_name
        varchar role
        timestamp created_at
        timestamp updated_at
    }

    ORGANIZATIONS {
        bigint id PK
        varchar name
        varchar description
        bigint created_by FK
        timestamp created_at
        timestamp updated_at
    }

    ORGANIZATION_MEMBERS {
        bigint id PK
        bigint organization_id FK
        bigint user_id FK
        varchar role
        varchar status
        timestamp created_at
        timestamp updated_at
    }

    API_KEYS {
        bigint id PK
        bigint user_id FK
        bigint organization_id FK
        varchar api_name
        varchar provider_name
        varchar masked_key
        varchar environment
        date creation_date
        date expiration_date
        text description
        varchar status
        timestamp created_at
        timestamp updated_at
    }

    NOTIFICATION_PREFERENCES {
        bigint id PK
        bigint user_id FK,UK
        boolean notify_30_days
        boolean notify_15_days
        boolean notify_7_days
        boolean notify_3_days
        boolean notify_1_day
        boolean notify_on_expiry
        boolean email_channel
        timestamp updated_at
    }

    NOTIFICATION_HISTORY {
        bigint id PK
        bigint api_key_id FK
        varchar recipient_email
        varchar notification_type
        date target_expiration_date
        varchar status
        text error_message
        timestamp sent_at
    }

    RENEWAL_HISTORY {
        bigint id PK
        bigint api_key_id FK
        date previous_expiration_date
        date new_expiration_date
        bigint renewed_by_user_id FK
        timestamp renewal_date
        varchar notes
    }
```

### Idempotency Guarantee
The table `notification_history` includes a unique constraint:
```sql
CONSTRAINT uk_notification_cycle UNIQUE (api_key_id, recipient_email, notification_type, target_expiration_date)
```
This guarantees that reminders for a given milestone (e.g. 7 days before) are sent **exactly once** per expiration cycle. When an API key is renewed to a new target date, the next cycle begins automatically without collisions.

---

## 4. Technology Stack

### Backend
- **Java 21**: Modern LTS release utilizing modern language features.
- **Spring Boot 3.3.5**: Core framework providing dependency injection and embedded Tomcat.
- **Spring Security 6**: Session-based authentication, BCrypt password hashing, and CSRF protection.
- **Spring Data JPA & Hibernate 6**: Object-Relational Mapping (ORM) and dynamic repository queries.
- **Flyway**: Production database schema version control and migration.
- **Spring Boot Starter Mail**: JavaMailSender dispatching HTML-formatted expiration notices.
- **Spring Task Scheduling**: Background daily cron triggers at 9:00 AM (Asia/Kolkata).

### Frontend
- **HTML5 & CSS3**: Responsive developer dark theme.
- **Bootstrap 5.3**: Modern UI components, responsive grids, progress bars, and modals.
- **Vanilla JavaScript (ES6+)**: Fetch API communication with CSRF token handling. Single-origin deployment served directly from `src/main/resources/static/`.

### Testing & Database
- **MySQL 8.0**: Relational database engine.
- **H2 In-Memory Database**: For fast, isolated unit and integration testing.
- **JUnit 5 & Mockito**: Unit test suite and MockMvc integration tests.

---

## 5. Core Modules & Key Features

### Module 1: Authentication & User Management
- Developer registration and session-based authentication.
- Password hashing via BCrypt (10-round adaptive salt).
- Role-based authorization (`ROLE_USER`, `ROLE_ORG_ADMIN`).
- Auto-provisioning of default notification preferences upon registration.

### Module 2: API Key Management
- Add, view, edit, and delete API key metadata.
- **Zero-Secret Storage**: Raw API secrets are intercepted at the boundary and converted into masked labels (e.g., `sk-proj-••••••••3A9F`). Secrets are never logged or stored in plain text.
- Live client-side masking preview as the user types.
- Search by keyword across name, provider, and description.
- Multi-criteria filtering by deployment environment (`DEVELOPMENT`, `TESTING`, `STAGING`, `PRODUCTION`) and status.

### Module 3: Expiration Tracking Engine
- Evaluates remaining days dynamically using `java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expirationDate)`.
- **Status Classification Rules**:
  - $> 30\text{ days}$: `ACTIVE` (Green badge)
  - $8\text{–}30\text{ days}$: `EXPIRING_SOON` (Cyan badge)
  - $4\text{–}7\text{ days}$: `WARNING` (Amber badge)
  - $1\text{–}3\text{ days}$: `CRITICAL` (Red badge)
  - $\le 0\text{ days}$: `EXPIRED` (Gray badge)

### Module 4: Automated Email Notification System
- Background scheduler triggers every morning at 9:00 AM (`Asia/Kolkata`).
- Automated milestone reminders: **30 days**, **15 days**, **7 days**, **3 days**, **1 day**, and **on the expiration date**.
- User-customizable notification preference toggles.
- Zero-duplicate idempotency check against `notification_history`.
- Responsive HTML emails with urgency badges and renewal action links.

### Module 5: Centralized Analytics Dashboard
- 5 KPI summary cards: Total Keys, Active, Expiring Soon, Critical Alert, Expired.
- Dynamic urgency alert banner displayed when critical keys are detected.
- Upcoming expirations list sorted chronologically by remaining days.
- Visual provider distribution progress bars (OpenAI, Stripe, AWS, Google, GitHub).
- Recent automated alert audit feed.

### Module 6: API Key Renewal & Lifecycle History
- Interactive Renewal Modal suggesting an automatic 1-year extension.
- Optional key rotation support (update masked token identifier upon renewal).
- Automatic status recalculation (transitioning `CRITICAL`/`EXPIRED` keys back to `ACTIVE`).
- Full audit logging in `renewal_history` (previous date, new date, user, timestamp, notes).
- Automatic reset of the notification cycle for future milestones.

### Module 7: Organization Management & Multi-Tenancy
- Create organizations and collaborate with team members.
- Invite members by email or username.
- Granular permissions (`ADMIN` vs `MEMBER`).
- Organization-wide expiration monitoring and assigned key tracking.
- Multi-tenant data isolation: members cannot view or manage other organizations' keys.

---

## 6. Project Directory Structure

```
e:\Key_Expire_Project
│   pom.xml                                  # Maven dependencies & plugins
│   Dockerfile                               # Multi-stage Docker container build
│   docker-compose.yml                       # Multi-container orchestration (App + MySQL 8)
│   api_key_sentinel_postman_collection.json # Postman API collection
│   README.md                                # Project documentation
│
├───src/main/java/com/sentinel
│   │   ApiKeySentinelApplication.java       # Main entry point (@EnableScheduling)
│   ├───config                               # Security, Mail, MVC configuration
│   ├───controller                           # REST Controllers (Auth, Keys, Dashboard, Orgs)
│   ├───dto                                  # Request and Response DTOs
│   ├───entity                               # JPA Entities & Enums
│   ├───exception                            # Global Exception Handler & custom exceptions
│   ├───repository                           # Spring Data JPA Repositories
│   ├───scheduler                            # Daily 9:00 AM cron expiration task
│   ├───service                              # Business logic, Expiration & Reminder engines
│   └───util                                 # KeyMaskingUtil (Zero-secret protection)
│
├───src/main/resources
│   │   application.properties               # Default & local configuration
│   │   application-prod.properties          # Production deployment profile
│   ├───db/migration
│   │       V1__create_initial_schema.sql    # Flyway database schema definition
│   └───static                               # Complete Frontend Web Application
│       ├───css/styles.css                   # Custom dark-theme styling
│       ├───js                               # Fetch API scripts (auth, keys, dashboard, orgs)
│       ├───index.html                       # Landing & session redirect router
│       ├───login.html                       # Login page
│       ├───register.html                    # Registration page
│       ├───dashboard.html                   # Analytics dashboard
│       ├───keys.html                        # API keys inventory & table view
│       ├───add-key.html                     # Add API key form with live masking
│       ├───edit-key.html                    # Edit API key metadata
│       ├───key-details.html                 # Key details & countdown timer
│       ├───renewal-history.html             # Audit trail of renewals
│       ├───notifications.html               # Notification audit logs
│       ├───preferences.html                 # Reminder milestone preferences
│       ├───organizations.html               # Team management & org dashboard
│       └───profile.html                     # User profile page
│
└───src/test/java/com/sentinel               # 13 Automated Test Suites (Unit & Integration)
```

---

## 7. Setup & Installation Guide

### Prerequisites
- **Java Development Kit (JDK) 21** or later installed.
- **Maven 3.9+** (or use the included Maven wrapper).
- **MySQL 8.0** server installed and running.

---

### Step 1: Create the MySQL Database
Log in to MySQL Workbench, phpMyAdmin, or your MySQL CLI:
```sql
CREATE DATABASE IF NOT EXISTS api_key_sentinel_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

---

### Step 2: Configure Environment Variables
Set database and SMTP credentials in your environment (or edit [application.properties](file:///e:/Key_Expire_Project/src/main/resources/application.properties)):

#### On Windows (PowerShell):
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/api_key_sentinel_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"

# Optional: SMTP Email Alerts Configuration (e.g. Gmail)
$env:SMTP_HOST="smtp.gmail.com"
$env:SMTP_PORT="587"
$env:SMTP_USERNAME="your-email@gmail.com"
$env:SMTP_PASSWORD="your-google-app-password"
```

#### On Linux / macOS:
```bash
export DB_URL="jdbc:mysql://localhost:3306/api_key_sentinel_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
export DB_USERNAME="root"
export DB_PASSWORD="your_mysql_password"
```

---

### Step 3: Build & Run the Application

#### Option A: Running with Maven
```bash
mvn clean spring-boot:run
```

#### Option B: Running in IntelliJ IDEA
1. Open IntelliJ IDEA $\rightarrow$ **File** $\rightarrow$ **Open** $\rightarrow$ Select `e:\Key_Expire_Project`.
2. Wait for Maven dependencies to import.
3. Locate `src/main/java/com/sentinel/ApiKeySentinelApplication.java`.
4. Click **Run**. Flyway will execute migrations and initialize all tables.

---

### Step 4: Access the Web Application
Open your browser and navigate to:
```
http://localhost:8080
```
- Click **Register here** to create your first account.
- Add an API key and explore the dashboard!

---

### Step 5: Running with Docker & Docker Compose
To run the entire application stack including MySQL in isolated Docker containers:
```bash
docker-compose up -d --build
```
Access the application at `http://localhost:8080`.

---

## 8. REST API Endpoints Reference

| HTTP Method | Endpoint | Description | Role / Auth |
|---|---|---|---|
| **POST** | `/api/auth/register` | Register a new user | Public |
| **POST** | `/api/auth/login` | Authenticate user and issue session | Public |
| **GET** | `/api/auth/me` | Get authenticated user profile | Authenticated |
| **GET** | `/api/auth/csrf` | Fetch CSRF token for Fetch client | Public |
| **POST** | `/api/auth/logout` | Invalidate session | Authenticated |
| **GET** | `/api/dashboard` | Dashboard metrics & provider analytics | Authenticated |
| **POST** | `/api/keys` | Add a new API key | Authenticated |
| **GET** | `/api/keys` | List keys (supports `query`, `environment`, `status`, `sortBy`, `sortDir`) | Authenticated |
| **GET** | `/api/keys/{id}` | Get key details | Owner / Org Member |
| **PUT** | `/api/keys/{id}` | Update key metadata | Owner / Org Member |
| **DELETE** | `/api/keys/{id}` | Permanently delete key | Owner / Org Member |
| **GET** | `/api/keys/expiring` | Query keys expiring within $N$ days | Authenticated |
| **GET** | `/api/keys/expired` | Query expired keys | Authenticated |
| **POST** | `/api/keys/{id}/renew` | Renew API key & reset reminder cycle | Owner / Org Member |
| **GET** | `/api/keys/{id}/renewals`| Get renewal history for a key | Owner / Org Member |
| **GET** | `/api/keys/renewals/all`| Get all renewals for current user | Authenticated |
| **POST** | `/api/scheduler/run-check`| Trigger manual expiration & reminder scan | Authenticated |
| **GET** | `/api/scheduler/status` | View scheduler cron & execution status | Authenticated |
| **GET** | `/api/notifications` | View notification audit history | Authenticated |
| **GET** | `/api/notifications/preferences` | Get reminder preferences | Authenticated |
| **PUT** | `/api/notifications/preferences` | Update reminder preferences | Authenticated |
| **POST** | `/api/notifications/test-email` | Send diagnostic test alert | Authenticated |
| **POST** | `/api/organizations` | Create an organization | Authenticated |
| **GET** | `/api/organizations` | List user's organizations | Authenticated |
| **GET** | `/api/organizations/{id}/dashboard`| Organization-wide metrics & keys | Org Member |
| **POST** | `/api/organizations/{id}/members` | Add member by email/username | Org Admin |
| **DELETE** | `/api/organizations/{id}/members/{userId}`| Remove member from organization | Org Admin |
| **GET** | `/api/organizations/{id}/keys` | List organization API keys | Org Member |

---

## 9. Automated Testing Suite

The application includes **13 comprehensive test suites** covering unit logic, expiration scenarios, scheduler invocation, and MockMvc integration tests backed by an in-memory H2 database:

To execute all tests:
```bash
mvn clean test
```

### Key Test Suites:
- `AuthControllerIntegrationTest`: Tests registration, validation error mapping, and session establishment.
- `ApiKeySecurityIntegrationTest`: Tests endpoint authorization, input constraints, and cross-user IDOR access rejection.
- `NotificationIdempotencyIntegrationTest`: Tests database duplicate prevention across multiple scheduler runs.
- `ExpirationEngineServiceTest`: Tests all 5 threshold boundaries ($>30, 8\text{–}30, 4\text{–}7, 1\text{–}3, \le 0$ days).
- `ApiKeyRenewalServiceTest`: Tests expiration date extension, secret rotation, and status reset.
- `OrganizationServiceTest`: Tests role elevation, member invitation, and creator protection.

---

## 10. Postman Testing Guide

A complete, pre-configured Postman Collection is provided in the project root:
- File: [api_key_sentinel_postman_collection.json](file:///e:/Key_Expire_Project/api_key_sentinel_postman_collection.json)

### To import and use:
1. Open Postman $\rightarrow$ Click **Import** $\rightarrow$ Select `api_key_sentinel_postman_collection.json`.
2. The collection includes all 7 modules organized with request bodies and URL parameters.
3. Execute **Login User** first; Postman will store the session cookie automatically for all subsequent requests.

---

## 11. Final Checklist & Demonstration

| Requirement | Implementation Status |
|---|---|
| User Registration & Login | Verified with BCrypt and session cookies |
| API Key CRUD & Search/Filter | Verified with multi-parameter JPQL filtering |
| Zero-Secret Masking Protection | Verified via `KeyMaskingUtil` |
| Expiration Tracking Engine | Verified via `ChronoUnit` with 5 status badges |
| Automated Email Reminders | Verified via `JavaMailSender` & 6 milestone intervals |
| Idempotency Protection | Verified via `uk_notification_cycle` constraint |
| Real-Time Dashboard UI | Verified with 5 KPI cards & provider distribution |
| Key Renewal & Audit Trail | Verified via `renewal_history` with cycle reset |
| Organization Multi-Tenancy | Verified with `ADMIN`/`MEMBER` permissions |
| 11 Responsive Web Pages | Verified HTML5, CSS3, JavaScript, & Bootstrap 5 |
| 13 Automated Test Suites | Verified with JUnit 5, Mockito, & H2 test profile |
| Container Deployment | Verified via `Dockerfile` and `docker-compose.yml` |

---

## 12. License
This project is licensed under the MIT License – suitable for academic evaluation, final-year capstone submissions, and production software portfolios.

#   o k - d o n e  
 #   A P I _ K E Y _ S e n t i a l  
 