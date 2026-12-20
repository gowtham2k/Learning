# JDBC: Connection, Statement & PreparedStatement

> **Class:** L21 · **Section:** 03-jdbc-basics · [⬅ Prev](01-in-memory-vs-database.md) · [🏠 Index](../README.md) · [Next ➡](03-resultset-and-manual-mapping.md)

## 📖 Definition
> **JDBC (Java Database Connectivity)** is Java's standard API for talking to relational databases. You open a **Connection**, send SQL using a **Statement** or **PreparedStatement**, and read the results.

| Term | Definition |
|---|---|
| **JDBC API** | The interfaces in `java.sql` (`Connection`, `Statement`, `ResultSet` ...). They are the same for every database. |
| **JDBC Driver** | The database-specific library that implements those interfaces. For MySQL it is `mysql-connector-j`. |
| **DriverManager** | A class that picks the right driver from the URL and opens a `Connection`. |
| **Connection** | An open session (a network link) to the database. |
| **Statement** | Sends a **fixed** SQL string to the DB. |
| **PreparedStatement** | Sends SQL with `?` **placeholders**. The DB compiles it once, and you then fill in the values safely. |
| **SQL Injection** | An attack where user input is pasted into SQL and changes what the query does. |
| **Connection pool** | A set of ready-to-use connections that the app reuses (e.g. **HikariCP**). |

## 🧒 Explain Like I'm New
- **JDBC API** = a universal **power plug shape**.
- **Driver** = the **adapter** for each country (MySQL, PostgreSQL ...).
- **Connection** = the **phone call** to the DB.
- **Statement** = shouting a full sentence down the phone.
- **PreparedStatement** = a **printed form with blanks**: "Insert employee __ named __". The DB reads the form once. Next time you only send the blanks, which is faster and safer. Whatever the user writes in a blank can only ever be *data*, never *instructions*.

## 🗺️ Diagram

```mermaid
flowchart LR
    R[EmployeeRepository] --> DM[DriverManager]
    DM --> DRV["mysql-connector-j (driver)"]
    DRV --> CON[Connection]
    CON --> ST["Statement / PreparedStatement"]
    ST -- SQL --> DB[(MySQL)]
    DB -- "ResultSet / row count" --> ST
```

**JDBC URL anatomy**: `jdbc:mysql://localhost:3306/employee_db_82`
```mermaid
flowchart LR
    A["jdbc:"] --> B["mysql:"] --> C["//localhost"] --> D[":3306"] --> E["/employee_db_82"]
    A -.- A1[protocol]
    B -.- B1["sub-protocol = which driver"]
    C -.- C1[host]
    D -.- D1["port (MySQL default)"]
    E -.- E1[database name]
```

## 💻 Example
**1) Get a connection** (lazy singleton from class):
```java
private static Connection connection = null;

private static Connection getConnection() throws SQLException {
    if (connection == null) {   // create only once, then reuse
        connection = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/employee_db_82",
            "root",
            System.getenv("DB_PASSWORD"));   // read from an environment variable, never hard-code
    }
    return connection;
}
```

**2) Create the table when the repository bean is created**
```java
EmployeeRepository() throws SQLException {
    createEmployeeTable();
}

private void createEmployeeTable() throws SQLException {
    String sql = "CREATE TABLE IF NOT EXISTS employees(id int primary key, name varchar(50), " +
                 "age int, department varchar(20), employmentType varchar(20), " +
                 "salary bigint, joiningDate date)";
    getConnection().createStatement().execute(sql);   // IF NOT EXISTS -> safe on restart
}
```

**3) Insert using a PreparedStatement**
```java
String sql = "INSERT INTO employees(id, name, age, department, employmentType, salary, joiningDate) " +
             "VALUES (?, ?, ?, ?, ?, ?, ?)";             // ? = placeholders (1-based)

PreparedStatement ps = getConnection().prepareStatement(sql);
ps.setInt(1, employee.getId());
ps.setString(2, employee.getName());
ps.setInt(3, employee.getAge());
ps.setString(4, employee.getDepartment().name());       // enum -> "TECH"
ps.setString(5, employee.getEmploymentType().name());
ps.setLong(6, employee.getSalary());
ps.setDate(7, new java.sql.Date(employee.getJoiningDate().getTime())); // util.Date -> sql.Date
ps.executeUpdate();
```

**Why not just build the string? (SQL injection)**
```java
// ❌ Statement + string concatenation
String sql = "SELECT * FROM employees WHERE name = '" + name + "'";
// attacker sends name =  x' OR '1'='1
// SQL becomes: SELECT * FROM employees WHERE name = 'x' OR '1'='1'  -> returns EVERY row!

// ✅ PreparedStatement
PreparedStatement ps = conn.prepareStatement("SELECT * FROM employees WHERE name = ?");
ps.setString(1, name);   // treated purely as a value, can't change the query
```

| | Statement | PreparedStatement |
|---|---|---|
| SQL | Fixed string | Template with `?` |
| Compiled by DB | Every time | Once, then reused (cached) |
| SQL injection safe? | ❌ No (if you concatenate input) | ✅ Yes |
| Good for | Fixed DDL like `CREATE TABLE` | Anything with user input |

**Which execute method?**

| Method | Use for | Returns |
|---|---|---|
| `executeQuery()` | `SELECT` | `ResultSet` (rows) |
| `executeUpdate()` | `INSERT` / `UPDATE` / `DELETE` (DML) | `int` = rows affected |
| `execute()` | Anything (e.g. `CREATE TABLE`) | `boolean` (true if a ResultSet came back) |

## ⚠️ Common Mistakes & Gotchas
- **Placeholders start at 1, not 0.** `ps.setInt(0, ...)` throws an exception.
- **Calling `executeQuery()` on an INSERT** → error. Use `executeUpdate()` or `execute()`.
- **`Integer` → `setInt()` when the value is `null`** → `NullPointerException` (auto-unboxing). Use `ps.setNull(...)` or validate first.
- **One shared static `Connection`** (as in class) is fine for learning, but it is **not thread-safe** for many parallel requests, and it can't recover if the DB drops the connection. Real apps use a **connection pool**. Spring Boot gives you **HikariCP** by default once you add `spring-boot-starter-jdbc`/`data-jpa`.
- **Never hard-code DB passwords.** Use environment variables or a secrets manager.
- **Not closing resources:** real code uses `try-with-resources` for `Connection`, `PreparedStatement` and `ResultSet`.

## 📝 From Your Notes (clarified)
> *"Hibernate will also executes the prepared statements, it also want to optimize on the network calls"*

✅ Correct. Hibernate uses **PreparedStatements** under the hood, so you get the same safety and caching benefits automatically. (You'll see `?` in the SQL that `show-sql` prints.)

## ✅ Quick Recap
- JDBC = standard API. Driver = DB-specific implementation (`mysql-connector-j`).
- `DriverManager.getConnection(url, user, pwd)` opens a `Connection`.
- Prefer **PreparedStatement**: it's precompiled and **safe from SQL injection**.
- `executeQuery` → SELECT, `executeUpdate` → INSERT/UPDATE/DELETE, `execute` → anything.
- Real apps use a connection pool (HikariCP), not one static connection.

## 🧠 Check Yourself
1. Which part of `jdbc:mysql://localhost:3306/employee_db_82` tells Java which driver to use?
<details><summary>Answer</summary>The sub-protocol <code>mysql</code>. DriverManager finds the driver that accepts <code>jdbc:mysql:</code> URLs.</details>

2. Give two reasons to prefer PreparedStatement.
<details><summary>Answer</summary>(1) It prevents SQL injection, because values are never treated as SQL. (2) Better performance: the query is compiled once and reused with new values.</details>

3. What does `executeUpdate()` return for `DELETE FROM employees WHERE age > 60` if 3 rows match?
<details><summary>Answer</summary><code>3</code>, the number of rows affected.</details>
