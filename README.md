# Online Reservation System

## Project Overview
The Online Reservation System is a Java-based desktop application developed to simplify train ticket booking and cancellation. Users can register, log in, view available trains, book tickets, and cancel reservations using a unique PNR number.

## Technologies Used
- Java 25
- Java Swing (GUI)
- JDBC
- MySQL 8.0
- Maven
- IntelliJ IDEA

## Features
1. User Registration
2. Secure Password Hashing
3. User Login Authentication
4. View Available Trains
5. Train Selection
6. Automatic Train Details
7. Ticket Booking
8. Unique PNR Generation
9. Search Reservation Using PNR
10. Ticket Cancellation
11. Logout Functionality
12. Input Validation

## Database
Database Name: `reservation_db`

### Tables
- `users` – Stores user registration details.
- `trains` – Stores train information.
- `reservations` – Stores ticket reservation details.

## Project Structure
```text
OnlineReservationSystem
├── src
│   └── main
│       ├── java
│       │   └── com.reservation
│       │       ├── Main.java
│       │       ├── LoginFrame.java
│       │       ├── RegisterFrame.java
│       │       ├── PasswordUtil.java
│       │       ├── DBConnection.java
│       │       ├── TestConnection.java
│       │       ├── ReservationFrame.java
│       │       ├── CancellationFrame.java
│       │       └── AvailableTrainsFrame.java
│       └── resources
│           └── images
├── pom.xml
└── README.md
```

## How to Run the Project

1. Install Java JDK 25.
2. Install MySQL Server and MySQL Workbench.
3. Create the database `reservation_db`.
4. Create the required tables: `users`, `trains`, and `reservations`.
5. Insert train records into the `trains` table.
6. Configure your MySQL username and password in `DBConnection.java`.
7. Open the project in IntelliJ IDEA.
8. Reload Maven dependencies.
9. Run `Main.java`.

## Project Developed Using
Java, Swing, JDBC, MySQL and Maven.

## Author
Anusha S

## Project
Oasis Infobyte Java Development Internship
