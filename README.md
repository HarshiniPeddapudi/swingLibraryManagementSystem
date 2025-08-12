

```markdown
# Library Management System

## Project Overview
This is a simple Java-based Library Management System that allows users to manage books in a library. The system supports adding new books, viewing available books, updating book quantities, deleting books, and searching for books. The application connects to a MySQL database to store and retrieve library data.

## Technologies Used
- Java (JDK 21)
- MySQL Database
- JDBC (Java Database Connectivity)
- MySQL Connector/J (JDBC driver)
- Command Line Interface (CLI)

## Project Structure

```

LibraryManagement/
├── lib/
│   └── mysql-connector-j-9.4.0.jar
├── src/
│   ├── Main.java
│   ├── LibraryOperations.java
│   └── DBConnection.java
├── library\_db.sql
└── README.md

````

## How to Setup and Run

### 1. Set up MySQL Database  
Run the SQL script `library_db.sql` in your MySQL server (using MySQL Workbench or command line) to create the database and tables:

```bash
mysql -u your_username -p < library_db.sql
````

### 2. Configure Database Credentials

Update the `DBConnection.java` file with your MySQL username and password:

```java
private static final String USER = "root";
private static final String PASSWORD = "Harshini@1808";
```

### 3. Compile and Run Java Project

From your project root folder, compile the Java source files including the MySQL connector jar:

```bash
javac -cp ".;lib/mysql-connector-j-9.4.0.jar" src/*.java -d bin
```

Run the program:

```bash
java -cp "bin;.\\lib\\mysql-connector-j-9.4.0.jar" Main
```

---

## Sample Output

```
=== Library Management System ===
1. Add Book
2. View Books
3. Update Book Quantity
4. Delete Book
5. Search Books
6. Exit
Choose an option:
```

---

## Author

Harshini Peddapudi

```


