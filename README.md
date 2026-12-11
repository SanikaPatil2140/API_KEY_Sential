<div align="center">

# API Key Sentinel

**Smart API Key Expiration Monitoring & Management System**

*Never let an API key expire unexpectedly.*

A centralized web application for managing API keys, monitoring expiration dates, tracking renewals, and automating reminder notifications.

<br/>

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![License](https://img.shields.io/badge/License-Not%20Specified-lightgrey)

</div>

---

## Table of Contents

- [Overview](#overview)
- [Problem Statement](#problem-statement)
- [Key Features](#key-features)
- [Tech Stack](#tech-stack)
- [Application Architecture](#application-architecture)
- [Project Structure](#project-structure)
- [Installation & Setup](#installation--setup)
- [Run the Application](#run-the-application)
- [Run Tests](#run-tests)
- [API Testing](#api-testing)
- [Docker](#docker)
- [Security Notes](#security-notes)
- [Future Enhancements](#future-enhancements)
- [Developer](#developer)

## Overview

**API Key Sentinel** is a Java-based web application built with Spring Boot that helps developers and organizations keep track of their API credentials from a single, centralized location.

The application provides API key management, expiration monitoring, renewal tracking, scheduled checks, email notification support, and organization-level management. Its objective is to reduce manual tracking overhead and help teams avoid interruptions caused by expired API credentials.

## Problem Statement

Applications frequently depend on multiple API keys and external service credentials. When these credentials are tracked manually, it is easy to overlook an expiration date or lose track of a renewal.

API Key Sentinel addresses this challenge by consolidating key information, expiration status, renewal records, and reminders into one cohesive application.

## Key Features

| Feature | Description |
|---|---|
| API Key Management | Create, view, update, and manage API key records. |
| Expiration Monitoring | Identify keys that are approaching expiration or have already expired. |
| Email Notifications | Send reminder emails using configurable SMTP settings. |
| Scheduled Checks | Run automatic expiration checks using a configurable scheduler. |
| Renewal Tracking | Record key renewals and review renewal history. |
| Dashboard | View summary information across API keys. |
| Authentication | Register, log in, and access protected application features. |
| Organization Management | Manage organizations and their members. |
| Key Masking | Mask sensitive key values in application responses. |
| Notification Preferences | Manage notification preferences and review notification history. |

## Tech Stack

### Backend

- **Java 21** — Core programming language
- **Spring Boot 3.3.5** — Application framework
- **Spring MVC** — Web and REST endpoints
- **Spring Security** — Authentication and authorization
- **Spring Data JPA & Hibernate** — Data persistence
- **Jakarta Validation** — Request validation
- **Spring Boot Mail** — Email notification support

### Database & Tools

- **MySQL 8** — Primary database configuration
- **H2 Database** — Standalone local development profile
- **Flyway** — Database schema migrations
- **Maven** — Build and dependency management
- **Docker & Docker Compose** — Container configuration
- **Postman** — API testing

### Frontend

- **HTML5**
- **CSS3**
- **JavaScript**

## Application Architecture

The application is organized into layers that separate request handling, business logic, data access, and security responsibilities.

```text
                 User / Browser
                        |
                        v
               HTML, CSS, JavaScript
                        |
                        v
                Controller Layer
                        |
                        v
                  Service Layer
                   /          \
                  v            v
          Repository         Scheduler
                  |
                  v
              Database
           (MySQL / H2)
```

**Main application layers**

- **Controller** — Handles incoming HTTP requests and responses.
- **Service** — Contains application business logic.
- **Repository** — Performs database operations through Spring Data JPA.
- **Entity** — Defines persistent application models.
- **DTO** — Structures request and response data.
- **Security** — Contains authentication and user-details components.
- **Scheduler** — Runs periodic API key expiration checks.

## Project Structure

```text
Key_Expire_Project/
│
├── .mvn/
│   └── wrapper/                  # Maven Wrapper files
│
├── src/
│   ├── main/
│   │   ├── java/com/sentinel/
│   │   │   ├── config/           # Application configuration
│   │   │   ├── controller/       # REST controllers
│   │   │   ├── dto/              # Request and response objects
│   │   │   ├── entity/           # JPA entities and enums
│   │   │   ├── exception/        # Custom exception handling
│   │   │   ├── repository/       # Data access layer
│   │   │   ├── scheduler/        # Scheduled expiration checks
│   │   │   ├── security/         # Security and user details
│   │   │   ├── service/          # Business logic
│   │   │   └── util/             # Utility classes
│   │   │
│   │   └── resources/
│   │       ├── db/migration/     # Flyway SQL migrations
│   │       ├── static/           # HTML, CSS and JavaScript
│   │       ├── application.properties
│   │       ├── application-local.properties
│   │       └── application-prod.properties
│   │
│   └── test/                     # Unit and integration tests
│
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── mvnw.cmd
├── run-local.bat
├── run-local.ps1
└── api_key_sentinel_postman_collection.json
```

## Installation & Setup

### Prerequisites

Ensure the following are installed:

- [Java JDK 21](https://www.oracle.com/java/technologies/downloads/) or a compatible JDK 21 distribution
- [Git](https://git-scm.com/)
- MySQL 8 if the default database configuration is used
- Docker Desktop (optional, for container-based setup)

> **Note:** The project includes the Maven Wrapper (`mvnw.cmd`), so Maven does not need to be installed separately.

### 1. Clone the Repository

```bash
git clone https://github.com/SanikaPatil2140/API_KEY_Sential.git
```

### 2. Open the Project Folder

```bash
cd API_KEY_Sential
```

### 3. Configure the Application

Review the following configuration files:

- `src/main/resources/application.properties`
- `src/main/resources/application-local.properties`
- `src/main/resources/application-prod.properties`

**For the MySQL profile:**

1. Install and start MySQL 8.
2. Create the database `api_key_sentinel_db` (or allow the configured connection URL to create it).
3. Set the database connection environment variables.
4. Configure SMTP environment variables to enable real email notifications.

Example PowerShell environment variables:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/api_key_sentinel_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
$env:DB_USERNAME="your_mysql_username"
$env:DB_PASSWORD="your_mysql_password"

$env:SMTP_HOST="smtp.gmail.com"
$env:SMTP_PORT="587"
$env:SMTP_USERNAME="your_email"
$env:SMTP_PASSWORD="your_email_app_password"
```

> **Important:** Use your own values, and never commit credentials to version control.

## Run the Application

### Option A: Local H2 Profile (Quick Start)

The `local` profile uses a file-based H2 database and is configured for local development. It also uses local/mock mail settings rather than a real SMTP account.

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Alternatively, use the included Windows startup script:

```powershell
.\run-local.bat
```

### Option B: MySQL Configuration

After starting MySQL and setting the required environment variables, run:

```powershell
.\mvnw.cmd spring-boot:run
```

### Open the Application

When the application starts successfully, visit:

**http://localhost:8080**

The configured local H2 console is available at:

**http://localhost:8080/h2-console**

> **Warning:** The H2 console is intended for local development only. Do not expose it publicly.

## Run Tests

Run the project's automated tests with:

```powershell
.\mvnw.cmd test
```

The repository includes unit and integration tests for application services, authentication and security, notification behavior, and scheduled expiration checks.

## API Testing

A Postman collection is included in the project:

`api_key_sentinel_postman_collection.json`

1. Open Postman.
2. Select **Import**.
3. Choose the JSON collection file from the cloned project.
4. Start the application.
5. Send requests to the configured local server.

## Docker

The repository includes a `Dockerfile` and `docker-compose.yml`.

Build and start the configured services:

```bash
docker compose up --build
```

Stop the services:

```bash
docker compose down
```

> **Security:** Before using Docker Compose beyond a disposable local setup, review the MySQL credentials in `docker-compose.yml`. Replace hard-coded development credentials with secure environment variables or secrets, and do not deploy the supplied development credentials.

## Security Notes

- Never commit real passwords, SMTP credentials, API keys, tokens, or other secrets.
- Keep local database files and generated data out of version control.
- Use environment variables or a secrets manager for sensitive configuration.
- Use HTTPS and appropriate secure-cookie settings in a production deployment.
- Do not expose development tools such as the H2 console publicly.
- Review the Docker configuration and replace development credentials before deployment.

## Future Enhancements

Potential future improvements include:

- Integration with cloud secret-management platforms.
- Additional notification channels such as SMS or Slack.
- Advanced API key usage analytics and reporting.
- More detailed audit logs and activity tracking.
- Expanded monitoring and security insights.

## Developer

**Sanika Patil**

**GitHub:** [@SanikaPatil2140](https://github.com/SanikaPatil2140)

---

<div align="center">

### Thank you for visiting API Key Sentinel

*Monitor smarter. Renew on time. Keep your integrations running.*

</div>
