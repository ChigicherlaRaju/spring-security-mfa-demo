# <center> Spring Security MFA Demo

A Spring Boot application demonstrating **Multi-Factor Authentication (MFA)** using **Spring Security** by combining traditional **Form Login (Username & Password)** with **One-Time Token (OTT)** authentication.

---

## 📋 Table of Contents
- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Project Structure & Components](#project-structure--components)
- [Authentication Flow](#authentication-flow)
- [Setup & Running the Application](#setup--running-the-application)
- [Application Endpoints & Views](#application-endpoints--views)

---

## 🔍 Overview

This project showcases how to enforce step-up/multi-factor authentication in a Spring Boot web application:
1. **Factor 1:** Standard username and password authentication (`FormLogin`).
2. **Factor 2:** One-Time Token (`OTT`) verification.
3. **Background Maintenance:** A scheduled job that automatically cleans up expired one-time tokens from the database.
4. **Observability:** Aspect-Oriented Programming (AOP) logging to trace method execution across components.

---

## 🛠 Tech Stack

- **Java & Spring Boot** (`SpringSecurityMfaDemoApplication`)
- **Spring Security** (Form Login + One-Time Token Login)
- **Spring Data / JDBC / JPA** (`AppUserRepository`, `schema.sql`)
- **Spring Scheduling** (`ExpiredOttCleanupJob`)
- **Spring AOP** (`MethodLoggingAspect`)
- **Thymeleaf** (HTML templates for login, OTT entry, and profile pages)
- **Maven** (`pom.xml`)

---

## 🏗 Project Structure & Components

```text
spring-security-mfa-demo-1
├── pom.xml                                      # Maven dependencies and build configuration
└── src/main
    ├── java/com/raju/learning
    │   ├── SpringSecurityMfaDemoApplication.java # Main Spring Boot entry point
    │   ├── aop/
    │   │   └── MethodLoggingAspect.java         # AOP aspect for logging method calls and execution
    │   ├── config/
    │   │   ├── SecurityDefaultsConfig.java      # Core Spring Security filter chain & MFA rules
    │   │   ├── FormLoginConfig.java             # Custom configuration for Factor 1 (Password login)
    │   │   └── OttLoginConfig.java              # Custom configuration for Factor 2 (One-Time Token)
    │   ├── job/
    │   │   └── ExpiredOttCleanupJob.java        # Scheduled task to purge expired OTT records
    │   ├── model/
    │   │   └── AppUser.java                     # Domain entity representing application users
    │   ├── repository/
    │   │   └── AppUserRepository.java           # Data access layer for querying user records
    │   └── service/
    │       └── AppUserDetailsService.java       # Custom UserDetailsService loading AppUser for Spring Security
    └── resources
        ├── application.yaml                     # Application, database, and security properties
        ├── schema.sql                           # Database schema initialization (users & OTT tables)
        ├── static/css/
        │   └── default-ui.css                   # Styling for authentication and profile pages
        └── templates/
            ├── index.html                       # Landing / home page
            ├── password.html                    # Factor 1: Username & password login page
            ├── ott.html                         # Factor 2: One-Time Token verification page
            └── profile.html                     # Protected user profile page (requires full MFA)
```

### Key Component Responsibilities

| Component | Package | Responsibility |
| :--- | :--- | :--- |
| **`SecurityDefaultsConfig`** | `config` | Configures the `SecurityFilterChain`, authorization rules, password encoders, and ties together Form Login and OTT authentication. |
| **`FormLoginConfig`** | `config` | Customizes the primary username/password authentication behavior and redirect handlers (`/password`). |
| **`OttLoginConfig`** | `config` | Configures One-Time Token generation, delivery/logging, and verification endpoints (`/ott`). |
| **`AppUserDetailsService`** | `service` | Bridges `AppUserRepository` with Spring Security by loading user credentials and authorities during login. |
| **`AppUser` & `AppUserRepository`** | `model`, `repository` | Represents persisted user accounts and handles database lookups. |
| **`ExpiredOttCleanupJob`** | `job` | Runs periodically to delete expired or unused tokens so the token store remains clean. |
| **`MethodLoggingAspect`** | `aop` | Intercepts service/repository/config calls to log entry, exit, and execution details for debugging and auditing. |

---

## 🔄 Authentication Flow

```text
[User] 
  │
  ▼ (1) Accesses protected resource (/profile)
[SecurityFilterChain] ──► Redirects to Factor 1 (/password)
  │
  ▼ (2) Submits Username & Password (password.html)
[FormLoginConfig + AppUserDetailsService] ──► Validates credentials against DB
  │
  ▼ (3) Factor 1 Passed ──► Triggers OTT Generation & Redirects to Factor 2 (/ott)
[OttLoginConfig] ──► Generates One-Time Token (logged/sent to user)
  │
  ▼ (4) Submits One-Time Token (ott.html)
[OTT Authentication Filter] ──► Validates token & upgrades session to full MFA authority
  │
  ▼ (5) Access Granted
[User Profile (/profile - profile.html)]
```

1. **Initial Request:** An unauthenticated user visits a protected route such as `/profile`.
2. **Factor 1 (Password Verification):** Spring Security routes the user to `password.html`. `AppUserDetailsService` fetches the user via `AppUserRepository` and verifies the password.
3. **Token Generation:** Upon successful password verification, `OttLoginConfig` generates a One-Time Token and directs the user to `ott.html`.
4. **Factor 2 (OTT Verification):** The user submits the generated token. Once validated, the security context grants full authentication.
5. **Protected Access & Cleanup:** The user can now view `profile.html`. Meanwhile, `ExpiredOttCleanupJob` runs in the background to remove stale tokens.

---

## 🚀 Setup & Running the Application

### Prerequisites
- **Java 25** (or the version specified in `pom.xml`)
- **Maven 3.10+**

### Steps to Run

1. **Clone or extract the repository:**
   ```bash
   cd spring-security-mfa-demo
   ```

2. **Build the project:**
   ```bash
   mvn clean install
   ```

3. **Run the Spring Boot application:**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application:**
   Open your browser and navigate to:
   ```text
   http://localhost:8080
   ```

---

## 🌐 Application Endpoints & Views

| Route / Template | Access Level | Description |
| :--- | :--- | :--- |
| `/` (`index.html`) | Public | Application home / welcome page. |
| `/password` (`password.html`) | Public | Step 1 login form for username and password. |
| `/ott` (`ott.html`) | Partially Authenticated | Step 2 verification page to submit the One-Time Token. |
| `/profile` (`profile.html`) | Fully Authenticated (MFA) | Protected user profile accessible only after completing both factors. |
