# Setting Up Spring Boot with JPA + MySQL

> **Class:** L24 · **Section:** 04-orm-jpa-hibernate · [⬅ Prev](02-jpa-vs-hibernate.md) · [🏠 Index](../README.md) · [Next ➡](04-ddl-auto-modes.md)

## 📖 Definition
> To use JPA in Spring Boot you add the **`spring-boot-starter-data-jpa`** dependency (Spring Data JPA + Hibernate), a **JDBC driver** for your database, and the connection details in **`application.properties`**. Spring Boot then auto-configures a **DataSource**, starts **Hibernate**, and creates your repositories.

| Term | Definition |
|---|---|
| **Starter** | A "bundle" dependency that pulls in everything needed for a feature |
| **JDBC driver** | The library that knows how to talk to a specific DB (here `mysql-connector-j`) |
| **DataSource** | The object that hands out DB connections. Spring Boot uses **HikariCP**, a connection pool |
| **Connection pool** | A set of ready-made, reusable DB connections. Opening a new one per request is slow |
| **Dialect** | Tells Hibernate which "flavour" of SQL to generate (MySQL vs PostgreSQL...) |
| **EntityManagerFactory** | The JPA object (backed by Hibernate) that manages entities and runs queries |

## 🧒 Explain Like I'm New
Imagine moving into a new house and wanting electricity.
1. **Dependencies** = buying the wires and the meter (`data-jpa`, MySQL driver).
2. **`application.properties`** = telling the electricity company your **address and account** (URL, username, password).
3. **Spring Boot startup** = the electrician wires everything for you automatically.

If you buy the meter but never give an address, the electrician stops and complains. That's the famous error you saw in class:

```text
Failed to configure a DataSource: 'url' attribute is not specified
and no embedded datasource could be configured.
```
Before adding `data-jpa`, the app didn't need a database, so no URL was needed. Once JPA is on the classpath, Spring Boot **must** build a DataSource, and it can't without a URL.

## 🗺️ Diagram
**What happens at startup**
```mermaid
flowchart TD
    A["App starts: SpringApplication.run()"] --> B["Read application.properties"]
    B --> C["Create DataSource (HikariCP pool)"]
    C --> D["Create EntityManagerFactory (Hibernate)"]
    D --> E["Detect dialect from JDBC URL / DB"]
    E --> F["Scan classes with @Entity"]
    F --> G["Run DDL according to ddl-auto"]
    G --> H["Create repository beans (EmployeeRepository...)"]
    H --> I["App ready to serve APIs"]
```

## 💻 Example

### 1. `pom.xml` dependencies
```xml
<!-- Spring Data JPA + Hibernate (+ HikariCP) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- REST APIs -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- MySQL JDBC driver (NEW coordinates) -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```
> 📌 In L24–L26 the class used the **old** coordinates `mysql:mysql-connector-java:8.0.23`. MySQL renamed the artifact to **`com.mysql:mysql-connector-j`**. Use the new one; Spring Boot manages its version for you.

### 2. `application.properties`
```properties
spring.application.name=jpa-hibernate

# WHERE is the DB?  jdbc:<db-type>://<host>:<port>/<database-name>
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/employee_jpa_82?createDatabaseIfNotExist=true
spring.datasource.username=root
# Read from an environment variable, never hard-code passwords in files
spring.datasource.password=${DB_PASSWORD}

# Print every SQL that Hibernate runs to the console
spring.jpa.show-sql=true

# Let Hibernate create/alter tables from @Entity classes (see next lesson)
spring.jpa.hibernate.ddl-auto=update
```

| Property | What it does |
|---|---|
| `spring.datasource.url` | Address of the DB. `?createDatabaseIfNotExist=true` is a **MySQL driver** option that creates the database `employee_jpa_82` if it's missing |
| `spring.datasource.username` / `password` | Login for the DB |
| `spring.jpa.show-sql=true` | Logs SQL like `insert into employees (age, ...) values (?, ...)`. Great for learning. In production, logs usually go to **files** or a log system, not the console |
| `spring.jpa.hibernate.ddl-auto` | Should Hibernate manage tables? → [next lesson](04-ddl-auto-modes.md) |
| `hibernate.dialect` | **Not needed** in modern Spring Boot. Hibernate detects MySQL from the connection automatically. The class left it commented out |

### 3. What you see in the console with `show-sql=true`
```text
Hibernate: create table employees (id integer not null auto_increment, age integer, ...)
Hibernate: insert into employees (age,created_at,department,...) values (?,?,?,...)
```
The `?` are placeholders. Hibernate uses **PreparedStatements**, just like you did with JDBC.

## ⚠️ Common Mistakes & Gotchas
- **Adding `data-jpa` but no `spring.datasource.url`** → "Failed to configure a DataSource".
- **MySQL server not running / wrong port** → `Communications link failure`.
- **Wrong password** → `Access denied for user 'root'@'localhost'`.
- **Committing a real password** in `application.properties` to Git. Use environment variables (`${DB_PASSWORD}`).
- **Lombok getters not generated** (seen in class): enable annotation processing in the IDE and do a clean rebuild.
- `show-sql` does **not** log the `CREATE DATABASE` done by `createDatabaseIfNotExist`. That's the driver's work, not Hibernate's.

## 📝 From Your Notes (clarified)
> *"Spring.jpa.show-sql = true?"*

It prints every SQL statement that Hibernate sends to the DB. It's useful to see what the ORM is doing for you. The values appear as `?` (prepared statement placeholders).

> *"Spring.jpa.hibernate-ddl-auto=?? Update - this is the most used value"*

The exact property name is `spring.jpa.hibernate.ddl-auto` (a **dot** before `ddl-auto`). `update` is the common choice while learning. All values are explained in the next lesson.

## ✅ Quick Recap
- Add `spring-boot-starter-data-jpa` + `mysql-connector-j` (new coordinates).
- JPA on the classpath ⇒ Spring Boot **requires** a datasource URL.
- Configure URL, username, password (from env var) in `application.properties`.
- `show-sql=true` shows the SQL Hibernate runs. The dialect is auto-detected.
- At startup: DataSource → Hibernate → scan `@Entity` → DDL → repositories.

## 🧠 Check Yourself
1. Your app worked fine. You added `spring-boot-starter-data-jpa` and now it won't start. Why?
<details><summary>Answer</summary>
JPA needs a DataSource, and Spring Boot can't build one without `spring.datasource.url` (and there's no embedded DB like H2 on the classpath). Add the URL, username and password.
</details>

2. What does `?createDatabaseIfNotExist=true` do, and who does it, Hibernate or the driver?
<details><summary>Answer</summary>
It creates the database (schema) if it doesn't exist. The **MySQL JDBC driver** does it while connecting, not Hibernate.
</details>

3. Do you need to set `hibernate.dialect` for MySQL in Spring Boot 3?
<details><summary>Answer</summary>
No. Hibernate detects the database from the JDBC connection metadata.
</details>
