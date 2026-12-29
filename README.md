<p align="center">
  <img src="assets/images/hero-banner.png" alt="Brew & Bean — AOOP Coffee Shop Management System" width="100%" />
</p>

<p align="center">
  <img src="assets/badges/java.svg" alt="Java 17" />
  <img src="assets/badges/javafx.svg" alt="JavaFX 21" />
  <img src="assets/badges/mysql.svg" alt="MySQL 8.0 JDBC" />
  <img src="assets/badges/tests.svg" alt="JUnit 5 Maven CI" />
  <img src="assets/badges/license.svg" alt="MIT License" />
</p>

<p align="center">
  <a href="https://naafiu28.github.io/AOOP_Coffee_Shop_Management_System/"><strong>Live POS Demo (GitHub Pages) ↗</strong></a> •
  <a href="#features">Features</a> •
  <a href="#architecture--design-patterns">Architecture</a> •
  <a href="#quick-start">Quick Start</a> •
  <a href="#mysql-jdbc-setup">MySQL Setup</a> •
  <a href="#testing--ci">Testing &amp; CI</a> •
  <a href="#project-structure">Structure</a>
</p>

---

## Overview

**Brew & Bean — Coffee Shop Management System** is an **Advanced Object-Oriented Programming (AOOP)** university course project built with **Java 17**, **JavaFX 21**, **Maven**, **JUnit 5**, and **MySQL 8.0 JDBC**.

It reimagines the classic cafe shop desktop management workflow inspired by [MarcoMan's JavaFX Cafe Shop Management System playlist](https://youtube.com/playlist?list=PLX5hCViO2ncTCdMt5ozw3UjjfxPqIxdOq&si=csuJXKOPxkqIvjcZ) using clean layered architecture, polymorphic domain models, pluggable discount strategies, salted password hashing, parameterized SQL repositories, and automated CI testing.

> **Instant Demo Mode:** The JavaFX app launches immediately in offline in-memory mode with 10 seeded menu items and a default admin account — no database server required just to explore the UI. A complete MySQL 8.0 schema and parameterized `JdbcMenuRepository` are included for live DBMS/JDBC demonstrations.

---

## Features

| Module | Capabilities |
| :--- | :--- |
| **Authentication** | Login, Staff Registration (`BARISTA` role), and Forgot-Password reset via security question; salted SHA-256 hashing (`PasswordHasher`). |
| **Dashboard & KPIs** | Live cards for *Orders Today*, *Daily Income*, *Total Income*, and *Units Sold*, plus a JavaFX `BarChart` grouped by menu category. |
| **Menu & Inventory CRUD** | Add, update, inspect, and delete `HOT_COFFEE`, `COLD_DRINK`, and `BAKERY` items with validation on ID, name, price, and stock. |
| **Point of Sale (POS)** | Select items & quantities, manage cart lines, switch discount policies live, calculate 5% tax and change due, and validate combined stock atomically across duplicate cart lines. |
| **Receipts** | Formatted plain-text receipt preview inside the POS panel and one-click `.txt` export to `receipts/ORD-XXXXXXXX.txt`. |
| **Order History** | Audit table of completed orders showing order code, customer, discount strategy, units sold, total, cashier, and timestamp. |
| **MySQL 8.0 Ready** | Normalized schema (`users`, `menu_items`, `orders`, `order_items`), seed data, `v_daily_sales` & `v_top_products` views, and parameterized `JdbcMenuRepository`. |

---

## Architecture & Design Patterns

<p align="center">
  <img src="assets/images/oop-architecture.png" alt="Layered AOOP Architecture Diagram" width="100%" />
</p>

| AOOP Concept / Pattern | Where It Lives | How It's Applied |
| :--- | :--- | :--- |
| **Abstraction & Encapsulation** | `model/MenuItem.java` | Abstract base class guarding invariants (non-empty ID/name, non-negative price/stock, auto-unavailable at zero stock). |
| **Inheritance & Polymorphism** | `CoffeeBeverage`, `ColdDrink`, `BakeryItem` | Subclasses override `getCategory()` and `getPreparationNote()` for category-specific behavior. |
| **Strategy Pattern** | `strategy/DiscountStrategy.java` | Swappable checkout policies: `NoDiscount` (0%), `StudentDiscount` (10%), and `MemberDiscount` (15%). |
| **Repository / DAO Pattern** | `repository/*Repository.java` | Decouples `CafeService` and `AuthService` from storage so `InMemory*` and `JdbcMenuRepository` share the same contract. |
| **Security & Separation** | `security/PasswordHasher.java`, `DatabaseConfig.java` | Per-user random salt + SHA-256 (`MessageDigest.isEqual`) and environment-driven JDBC config (zero hardcoded secrets). |

---

## Demo Credentials

When running in default offline in-memory mode:

| Field | Value |
| :--- | :--- |
| **Username** | `admin` |
| **Password** | `admin123` |
| **Security Answer** (Forgot Password) | `espresso` |

> Replace or disable the seeded demo account before deploying in any shared environment.

---

## Quick Start

### Prerequisites
- **JDK 17+** (Temurin / OpenJDK recommended)
- **Apache Maven 3.8+**

### Run the Desktop App
```bash
git clone https://github.com/Naafiu28/AOOP-Coffee-Shop-Management-System.git
cd AOOP-Coffee-Shop-Management-System

mvn javafx:run
```

### Run Automated Tests
```bash
mvn -B test
```

---

## MySQL JDBC Setup

1. Load the schema and sample menu seed data into MySQL 8.0:
   ```bash
   mysql -u root -p < sql/cafe_schema.sql
   ```
2. Copy `.env.example` and configure your environment variables:
   ```bash
   # PowerShell example
   $env:CAFE_DB_URL="jdbc:mysql://localhost:3306/cafe_shop?useSSL=false&serverTimezone=UTC"
   $env:CAFE_DB_USER="root"
   $env:CAFE_DB_PASSWORD="your-password"
   ```
3. `JdbcMenuRepository` reads those variables through `DatabaseConfig` using parameterized `PreparedStatement` queries.

> **Security Note:** Never commit real passwords or `.env` files. Only `.env.example` is tracked in Git.

---

## Testing & CI

Automated GitHub Actions CI ([`.github/workflows/ci.yml`](.github/workflows/ci.yml)) compiles the full Maven project on **JDK 17 (Temurin)** and executes the **JUnit 5** suite on every push and pull request:

- `CafeServiceTest` — tax & total math, `StudentDiscount` / `MemberDiscount` / `NoDiscount`, empty-cart & insufficient-payment errors, combined stock checks across duplicate cart lines, dashboard KPIs, receipt formatting/export, and item deletion.
- `AuthServiceTest` — unique salted SHA-256 hashes, admin login, registration validation, duplicate rejection, and case-insensitive password reset.
- `MenuItemTest` — polymorphic subclass behavior, zero-stock auto-unavailability, and constructor invariant validation.

---

## Project Structure

```text
AOOP-Coffee-Shop-Management-System/
├── pom.xml                                  # Maven build (Java 17, JavaFX 21, MySQL, JUnit 5)
├── .env.example                             # Environment variable template for JDBC credentials
├── sql/
│   └── cafe_schema.sql                      # MySQL 8.0 schema, seed data & KPI views
├── src/
│   ├── main/
│   │   ├── java/com/naafiu/cafeshop/
│   │   │   ├── CafeShopApp.java             # JavaFX desktop UI (Auth, Dashboard, Inventory, POS, Orders)
│   │   │   ├── model/                       # Abstract MenuItem, subclasses, Order, OrderItem, User
│   │   │   ├── strategy/                    # DiscountStrategy + No / Student / Member strategies
│   │   │   ├── security/                    # Salted SHA-256 PasswordHasher
│   │   │   ├── repository/                  # Interfaces, InMemory* repos, JdbcMenuRepository, DatabaseConfig
│   │   │   └── service/                     # AuthService, CafeService, ReceiptGenerator
│   │   └── resources/styles/styles.css      # Espresso, cream & gold JavaFX stylesheet
│   └── test/java/com/naafiu/cafeshop/       # JUnit 5 unit test suite
├── assets/                                  # Custom hero banner, architecture diagram & SVG badges
└── .github/                                 # CI workflow, issue templates & PR template
```

---

## Inspiration & Credits

- Workflow concept inspired by [marcoman2/CafeShopManagementSystem](https://github.com/marcoman2/CafeShopManagementSystem) and [MarcoMan — JavaFX Cafe Shop Management System Playlist](https://youtube.com/playlist?list=PLX5hCViO2ncTCdMt5ozw3UjjfxPqIxdOq&si=csuJXKOPxkqIvjcZ).
- Developed by **Naafiu28** for AOOP coursework.

## License

Released under the [MIT License](LICENSE).
