# ParkEase — Parking Slot Booking System (JDBC)
**Java + JDBC + MySQL | Academic Project**

---

## Project Structure
```
ParkingSystem/
├── schema.sql                          ← Run this first in MySQL
├── README.md
└── src/
    └── com/parkease/
        ├── Main.java                   ← Entry point
        ├── model/
        │   ├── User.java
        │   ├── ParkingSlot.java
        │   └── Booking.java
        ├── dao/                        ← JDBC Layer (all SQL here)
        │   ├── UserDAO.java
        │   ├── ParkingSlotDAO.java
        │   └── BookingDAO.java         ← Transactions, FOR UPDATE lock
        ├── service/                    ← Business logic
        │   ├── UserService.java
        │   ├── BookingService.java
        │   └── AdminService.java
        ├── ui/
        │   └── ConsoleUI.java          ← Console menu interface
        └── util/
            └── DBConnection.java       ← JDBC connection manager
```

---

## Setup Instructions

### 1. Prerequisites
- Java 17+ (JDK)
- MySQL 8.x running locally
- `mysql-connector-java-8.x.x.jar` — download from [Maven Central](https://mvnrepository.com/artifact/mysql/mysql-connector-java)

### 2. Database Setup
```bash
mysql -u root -p < schema.sql
```
Or open MySQL Workbench, paste schema.sql, and run it.

### 3. Configure DB Credentials
Open `src/com/parkease/util/DBConnection.java` and update:
```java
private static final String USERNAME = "root";
private static final String PASSWORD = "your_mysql_password";
```

### 4. Compile
```bash
# Windows
javac -cp ".;mysql-connector-java-8.x.x.jar" -d out src/com/parkease/**/*.java

# Linux / macOS
javac -cp ".:mysql-connector-java-8.x.x.jar" -d out $(find src -name "*.java")
```

### 5. Run
```bash
# Windows
java -cp ".;out;mysql-connector-java-8.x.x.jar" com.parkease.Main

# Linux / macOS
java -cp ".:out:mysql-connector-java-8.x.x.jar" com.parkease.Main
```

---

## Default Credentials (from seed data)
| Role  | Email                  | Password  |
|-------|------------------------|-----------|
| Admin | admin@parkease.com     | admin123  |
| User  | arjun@example.com      | user123   |

---

## Key JDBC Concepts Used

| Concept | Where Used |
|---|---|
| `DriverManager.getConnection()` | `DBConnection.java` |
| `PreparedStatement` | All DAO classes (prevents SQL injection) |
| `Statement.RETURN_GENERATED_KEYS` | `BookingDAO.bookSlot()` |
| `conn.setAutoCommit(false)` | `BookingDAO.bookSlot()` — Transaction |
| `SELECT ... FOR UPDATE` | `BookingDAO.bookSlot()` — Row-level lock |
| `conn.commit()` / `conn.rollback()` | `BookingDAO` — Transaction control |
| `ResultSet` mapping | All DAO `mapRow()` methods |
| `TRANSACTION_SERIALIZABLE` | Prevents duplicate bookings |
| JOIN queries | `BookingDAO.getAllBookings()` |

---

## Modules Overview

**User Module** — Register, login, book a slot, view/cancel own bookings.

**Admin Module** — Add/remove slots, view all bookings, mark bookings complete, see live stats.

**Booking Module** — Handles the full transaction cycle: lock slot → insert booking → update status → commit.

**Database Module** — `DBConnection` manages connections; all DAOs use `PreparedStatement` exclusively.
