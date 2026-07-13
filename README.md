# Pharmacy Management System

A comprehensive pharmacy management system built with Java Swing.

## Features

- **User Management**: Secure login system for admins and pharmacists
- **Medicine Management**: Add, update, delete, and search medicines with stock tracking
- **Customer Management**: Maintain customer records and purchase history
- **Prescription Management**: Create and manage prescriptions
- **Billing System**: Generate bills with automatic stock updates
- **Supplier Management**: Track supplier information and orders
- **Audit Logging**: Comprehensive logging of all system activities

## Tech Stack

- Java 21
- Gradle Build System
- Oracle Database (JDBC)
- Swing GUI Framework

## Folder Structure

- `src/`: Source code
  - `gui/`: UI components
  - `dao/`: Database access layer
  - `models/`: Data models
  - `services/`: Business logic
  - `utils/`: Utility classes
  - `assets/`: Icons and images
- `lib/`: Dependencies (Oracle JDBC driver)
- `build/`: Compiled output

## Running the Application

```bash
# Run using Gradle
.\gradlew run

# Or build and run
.\gradlew build
java -cp "build\classes\java\main;build\resources\main;lib\ojdbc17.jar" gui.MainApp
```

## Database Setup

1. Run the `setup_database.sql` script in your Oracle database
2. Update database credentials in `DBConnection.java`

## Default Login

- Username: `admin`
- Password: `admin123`
