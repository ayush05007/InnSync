
# InnSync – Hotel Management & Booking System

InnSync is a Java-based hotel management and booking system developed using JDBC and SQLite. It provides functionality for managing rooms, customers, reservations and invoices through a console-based interface.

## Features

- Room management with Single, Double and Suite room categories.
- Room availability checking.
- Customer registration and management.
- Booking creation with automatically generated booking IDs.
- Booking search and cancellation.
- Invoice generation and background invoice exports.
- SQLite database integration for persistent storage.
- Activity logging and exception handling.

## Technologies Used

- Java
- JDBC
- SQLite
- SQLite JDBC Driver
- Multithreading

## Project Structure

```text
InnSync/
├── src/
│   ├── exception/
│   ├── model/
│   ├── service/
│   └── Main.java
├── lib/
│   └── sqlite-jdbc.jar
├── data/
│   └── schema.sql
└── run.bat
```

## Requirements

- Java Development Kit (JDK)
- Java compiler (`javac`)
- Windows operating system to use the included `run.bat` launcher.

## Running the Project

1. Clone or download this repository.
2. Ensure Java and `javac` are installed and configured in PATH.
3. Run `run.bat` from the project directory.

## Author

Ayush Dash
