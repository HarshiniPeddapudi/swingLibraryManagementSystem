
# Library Management System

## Table of Contents

1. [Project Overview](#project-overview)
2. [Features](#features)
3. [Technology Stack](#technology-stack)
4. [Setup Instructions](#setup-instructions)
5. [Installation & Running](#installation--running)
6. [Usage Instructions](#usage-instructions)
7. [Login Credentials](#login-credentials)
8. [Project Structure](#project-structure)
9. [How It Works](#how-it-works)
10. [Future Improvements](#future-improvements)
11. [Author](#author)

---

## Project Overview

This is a **Java-based Library Management System** with a graphical user interface (GUI) built using **Java Swing**.
The system allows **admin** users to manage books and view borrow history and **regular users** to search, borrow, and return books.

The project uses **MySQL** as the database and **JDBC** for connectivity. Passwords are stored securely as SHA-256 hashes.

---

## Features

**Admin Panel:**

* Add, update, and delete books
* View borrow history of all users
* Export borrow history as CSV
* View most borrowed books chart

**User Panel:**

* Search books by keyword
* View all available books
* Borrow books
* Return borrowed books and calculate fines automatically

---

## Technology Stack

* **Programming Language:** Java 8+
* **GUI Framework:** Java Swing
* **Database:** MySQL
* **Database Connectivity:** JDBC
* **Hashing:** SHA-256 for passwords

---

## Setup Instructions

**1. Clone or Download Project**

Place all files in a folder, e.g., `LibraryManagement`.

**2. MySQL Database Setup**

Open MySQL Workbench or terminal and run the script: `1_create_library_db.sql`.
This will create:

* `library_db` database
* `users`, `books`, and `borrow_history` tables
* Sample users and books

**Sample credentials:**

**Admin:**

* Username: `admin`
* Password: `admin123`

**Users:**

* Username: `student1` | Password: `user123`
* Username: `student2` | Password: `password123`

**3. Configure Database Connection**

Open `DBConnection.java` and update the following variables to match your MySQL setup:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/library_db";
private static final String USER = "root";           // your MySQL username
private static final String PASSWORD = "your_pass";  // your MySQL password
```

> Make sure the MySQL server is running before starting the application.

---

## Installation & Running

**1. Compile Java Code (with modules)**

```bash
javac -d out --module-path lib --add-modules java.desktop,java.sql src/module-info.java src/library/*.java
```

**2. Run the Application**

```bash
java --module-path out;lib --module library/library.Main
```

> `lib` folder should contain `mysql-connector-java-8.0.33.jar`.

---

## Usage Instructions

1. Launch the application.

2. Login with provided credentials (admin or user).

3. Depending on the role, the respective panel opens:

   * **Admin:** Manage books, view history, export CSV, chart.
   * **User:** Search, borrow, and return books.

4. All actions are saved directly to the MySQL database.

> To return to login, close the current panel and restart the application.

---

## Login Credentials

**Admin:**

* Username: `admin`
* Password: `admin123`

**Users:**

* Username: `student1` | Password: `user123`
* Username: `student2` | Password: `password123`

---

## Project Structure

```
LibraryManagement/
│── lib/                     # JDBC driver
│── out/                     # Compiled classes (after javac)
│── src/
│    ├── module-info.java
│    └── library/
│        ├── Main.java
│        ├── LoginFrame.java
│        ├── AdminPanel.java
│        ├── UserPanel.java
│        ├── BookOperations.java
│        ├── BorrowOperations.java
│        ├── DBConnection.java
│        └── HashUtil.java
│── 1_create_library_db.sql  # Database creation script
```

---

## How It Works

1. **Login System:**

   * User enters username & password.
   * Password is hashed using SHA-256 and verified against the database.
   * Correct credentials open AdminPanel or UserPanel based on role.

2. **Admin Panel:**

   * Fetches books from `books` table.
   * Allows adding/updating/deleting books using JDBC operations.
   * Borrow history fetched from `borrow_history` table.
   * Charts and CSV export are generated dynamically.

3. **User Panel:**

   * Displays all books in a table with search functionality.
   * Borrowing creates entries in `borrow_history` with due dates.
   * Returning calculates fines if the book is overdue.

---

## Future Improvements

* Implement **email notifications** for overdue books.
* Add **book reservation** system.
* Use **JavaFX** for a more modern UI.
* Introduce **role-based authentication** with more user types.
* Add **report generation** (PDF/Excel).

---

## Author

**Name:** Harshini Peddapudi
**Course:** B.Tech CSE – 4th Year
**Project:** Library Management System (Java Swing + MySQL)

---


