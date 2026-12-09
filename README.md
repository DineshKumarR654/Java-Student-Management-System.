# Java Student Management System

A menu-driven Java 17 console application for managing student records in MySQL. It uses Maven, JDBC, and MySQL Connector/J.

## Features

- Add, list, find by ID, search by name, update, and delete students.
- Filter students by department.
- Validate required fields, email addresses, year of study, and marks.
- Persist data in MySQL and use parameterized SQL statements.
- Keep database credentials outside the source code using environment variables.

## Prerequisites

Install the following on Windows:

1. **Java 17 or newer.** Install a JDK (not only a JRE), for example a current Temurin JDK. In PowerShell, check with `java -version` and `javac -version`.
2. **Apache Maven 3.8+.** Install Maven and add its `bin` directory to `PATH`; verify using `mvn -version`.
3. **MySQL Server 8+.** Install and start the MySQL service. The MySQL command-line client is useful for setup.
4. **Visual Studio Code** and the **Extension Pack for Java**.

Restart PowerShell or VS Code after changing `PATH` so they see the updated settings.

## Database setup

Open PowerShell and connect as a MySQL administrator (replace the account with the one configured during installation):

```powershell
mysql -u root -p
```

At the MySQL prompt, create a dedicated database account and database. Replace the example password with a strong local password; do not commit it:

```sql
CREATE DATABASE IF NOT EXISTS student_management;
CREATE USER IF NOT EXISTS 'student_app'@'localhost' IDENTIFIED BY 'Choose-A-Strong-Local-Password';
GRANT SELECT, INSERT, UPDATE, DELETE ON student_management.* TO 'student_app'@'localhost';
EXIT;
```

From the repository root, initialize the table using the MySQL account that owns the database (or another account with schema privileges):

```powershell
mysql -u root -p < src/main/resources/schema.sql
```

The schema is safe to run again; it creates the database and table if they do not already exist. The table uses `student_id` as its primary key and has constraints for required fields, year, and marks.

## Configure environment variables (PowerShell)

Set these for the current PowerShell session. This avoids placing credentials in source files or Git:

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/student_management?serverTimezone=UTC'
$env:DB_USER = 'student_app'
$env:DB_PASSWORD = 'Choose-A-Strong-Local-Password'
```

Set them in the same PowerShell window you will use to build and run the program. To persist variables for your Windows user, use the Windows Environment Variables settings; avoid `setx` for passwords on shared machines. Restart the terminal after changing persistent variables.

The application defaults `DB_URL` to the local `student_management` database if it is unset, but `DB_USER` and `DB_PASSWORD` must be configured. No real credentials are included in this repository.

## Open, build, run, and test

In VS Code, choose **File → Open Folder** and open the repository folder. Allow the Java extensions to import the Maven project. Alternatively, from PowerShell in the repository root:

```powershell
mvn clean test
mvn package
mvn exec:java
```

`mvn clean test` compiles the production and test code and runs the service validation tests. `mvn package` creates the application JAR under `target/`; `mvn exec:java` launches the interactive menu. The application requires MySQL to be running when launched. It does not create schema automatically; run `schema.sql` first.

## Using the application

Choose a menu number and follow the prompts:

1. Add student: enter a unique ID, full name, email, department, year (1–10), and marks (0–100).
2. List all students: displays records in aligned columns.
3. Find by ID.
4. Search by name: case-insensitive partial match.
5. Update: provide the ID and all replacement details.
6. Delete: enter the ID, review the record, then type `y` to confirm (any other response cancels).
7. Filter by department.
8. Exit.

Try each operation to verify CRUD behavior: add a student, list/search it, update a field and search again, then delete it with confirmation. Also test duplicate IDs, malformed email, out-of-range marks/year, a nonexistent ID, and an invalid menu choice; these should produce helpful messages rather than terminate the application.

## Troubleshooting

- **`mvn` or `java` is not recognized:** install the JDK/Maven, add their `bin` directories to `PATH`, and restart PowerShell/VS Code.
- **Cannot connect / connection refused:** start MySQL Server and verify the host and port in `DB_URL` (default port is 3306).
- **Access denied:** verify `DB_USER`/`DB_PASSWORD` and that the account is allowed to connect from `localhost` and has privileges on `student_management`.
- **Unknown database/table:** run the `mysql ... < src/main/resources/schema.sql` command from the repository root.
- **Driver not found:** run Maven from the project root and allow it to download dependencies; check network/proxy settings if dependency resolution fails.
- **Credentials seem missing in VS Code:** variables set in a PowerShell session are only visible to child processes launched from that session; start VS Code from that same session or configure user environment variables and restart it.

## Project layout

```text
src/main/java/com/studentmanagement/
  app/StudentManagementSystem.java
  dao/StudentDAO.java
  db/DatabaseConnection.java
  model/Student.java
  service/StudentService.java
src/main/resources/schema.sql
src/test/java/com/studentmanagement/service/StudentServiceTest.java
pom.xml
```

## Push your changes to GitHub

After reviewing the files and running tests, commit and push the working branch:

```powershell
git status
git add .
git commit -m "Build Java student management system"
git push -u origin copilot/student-management-system
```

Then create a pull request to merge `copilot/student-management-system` into `main`. Once merged, the repository URL to submit is `https://github.com/DineshKumarR654/Java-Student-Management-System.`
