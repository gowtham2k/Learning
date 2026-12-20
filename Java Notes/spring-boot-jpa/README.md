# 🌱 Spring Boot + Database + JPA + Hibernate — Study Guide

> Built from your class notes (*spring boot with db.pdf*) and the class code **L21 → L26** (JBDL-82).
> Each concept has its **own small file**. Read them in order, because every lesson answers a problem raised by the one before it.

---

## 🧭 How to read these docs

Every file follows the same layout, so you always know where to look:

| Section | What you get |
|---|---|
| 📖 **Definition** | The precise, "textbook" meaning |
| 🧒 **Explain Like I'm New** | The same idea in plain words with a real-life analogy |
| 🗺️ **Diagram** | A Mermaid picture of the flow |
| 💻 **Example** | Code from class (simplified) and the SQL it produces |
| ⚠️ **Common Mistakes** | Traps beginners fall into |
| 📝 **From Your Notes** | Your own PDF notes, confirmed or gently corrected |
| ✅ **Quick Recap** | 30-second revision |
| 🧠 **Check Yourself** | Small quiz with hidden answers |

> 💡 **Seeing the diagrams in VS Code:** open a file and press `Ctrl+Shift+V` (Markdown Preview).
> If the diagrams show up as plain code, install the extension **"Markdown Preview Mermaid Support"**. GitLab and GitHub show them automatically.

---

## 🗺️ The Big Story (why each lesson exists)

```mermaid
flowchart TD
    A["L21: Build Employee APIs<br/>Controller → Service → Repository"] --> B["L21-L23: Talk to MySQL with raw JDBC<br/>Connection, PreparedStatement, ResultSet"]
    B --> C{"Pain! Mapping every column<br/>by hand is error-prone"}
    C --> D["L23-L24: ORM idea<br/>JPA = rules, Hibernate = worker"]
    D --> E["L24-L25: Entity mapping<br/>@Entity, @Id, @GeneratedValue, @Enumerated"]
    E --> F["L25: Spring Data JPA<br/>JpaRepository gives CRUD for free"]
    F --> G["L26: Full CRUD + PUT/PATCH<br/>@Transactional"]
    G --> H["L26: Custom queries<br/>JPQL, Native SQL, Derived methods"]
```

## 🏗️ The Big Picture (one request, end to end)

```mermaid
flowchart LR
    Client["Postman / Browser"] -->|"JSON over HTTP"| DS["DispatcherServlet"]
    DS --> C["EmployeeController"]
    C --> S["EmployeeService"]
    S --> R["EmployeeRepository<br/>(interface)"]
    R --> SJR["SimpleJpaRepository<br/>(Spring Data JPA)"]
    SJR --> H["Hibernate<br/>(JPA implementation)"]
    H --> J["JDBC + MySQL driver"]
    J --> DB[("MySQL")]
```

In **L21–L23** you wrote the right half yourself (JDBC). From **L24** onwards, Spring Data JPA and Hibernate write it for you.

---

## 📚 Table of Contents

### 1️⃣ Spring Basics — `01-spring-basics/`
| # | Concept | Class |
|---|---|---|
| 1 | [Layered Architecture (Controller → Service → Repository)](01-spring-basics/01-layered-architecture.md) | L21 |
| 2 | [Beans & Stereotype Annotations (@Component, @Service, @Repository)](01-spring-basics/02-beans-and-stereotype-annotations.md) | L21 |
| 3 | [@Primary & @Qualifier (one interface, many beans)](01-spring-basics/03-primary-and-qualifier.md) | L25 |

### 2️⃣ Lombok — `02-lombok/`
| # | Concept | Class |
|---|---|---|
| 4 | [Lombok Annotations (@Getter, @Setter, @Data, …)](02-lombok/01-lombok-annotations.md) | L21/L23 |
| 5 | [Builder Pattern & Method Chaining](02-lombok/02-builder-pattern-and-method-chaining.md) | L23 |

### 3️⃣ JDBC Basics (the "hard way") — `03-jdbc-basics/`
| # | Concept | Class |
|---|---|---|
| 6 | [In-Memory vs Database Storage](03-jdbc-basics/01-in-memory-vs-database.md) | L21 |
| 7 | [JDBC Connection, Statement & PreparedStatement](03-jdbc-basics/02-jdbc-connection-and-statements.md) | L21 |
| 8 | [ResultSet & Manual Mapping](03-jdbc-basics/03-resultset-and-manual-mapping.md) | L23 |
| 9 | [DDL vs DML vs DQL](03-jdbc-basics/04-ddl-dml-dql.md) | L23/L24 |
| 10 | [AUTO_INCREMENT in MySQL](03-jdbc-basics/05-auto-increment.md) | L23 |

### 4️⃣ ORM, JPA & Hibernate — `04-orm-jpa-hibernate/`
| # | Concept | Class |
|---|---|---|
| 11 | [What is ORM?](04-orm-jpa-hibernate/01-what-is-orm.md) | L23 |
| 12 | [JPA vs Hibernate vs Spring Data JPA](04-orm-jpa-hibernate/02-jpa-vs-hibernate.md) | L23/L24 |
| 13 | [Spring Boot JPA Setup (dependencies & properties)](04-orm-jpa-hibernate/03-spring-boot-jpa-setup.md) | L24 |
| 14 | [ddl-auto Modes (none, validate, update, create, create-drop)](04-orm-jpa-hibernate/04-ddl-auto-modes.md) | L24 |

### 5️⃣ Entity Mapping — `05-entity-mapping/`
| # | Concept | Class |
|---|---|---|
| 15 | [@Entity, @Id, @Table, @Column](05-entity-mapping/01-entity-id-table-column.md) | L24/L25 |
| 16 | [Primary Key Generation (IDENTITY vs AUTO) + int vs Integer](05-entity-mapping/02-primary-key-generation.md) | L24/L25 |
| 17 | [@Enumerated (ORDINAL vs STRING)](05-entity-mapping/03-enumerated.md) | L24 |
| 18 | [@CreationTimestamp & @UpdateTimestamp](05-entity-mapping/04-timestamps.md) | L24/L25 |
| 19 | [Relationships Intro (@OneToOne, @OneToMany, …)](05-entity-mapping/05-relationships-intro.md) | L24 |

### 6️⃣ Spring Data Repositories — `06-spring-data-repositories/`
| # | Concept | Class |
|---|---|---|
| 20 | [JpaRepository<T, ID>](06-spring-data-repositories/01-jpa-repository.md) | L25 |
| 21 | [Repository Hierarchy & SimpleJpaRepository](06-spring-data-repositories/02-repository-hierarchy-and-simplejparepository.md) | L25 |
| 22 | [CRUD Operations, Optional, findById vs getById](06-spring-data-repositories/03-crud-operations.md) | L26 |
| 23 | [save() = Upsert (persist vs merge)](06-spring-data-repositories/04-save-upsert-persist-merge.md) | L26 |

### 7️⃣ REST APIs & Transactions — `07-rest-apis-and-transactions/`
| # | Concept | Class |
|---|---|---|
| 24 | [PUT vs PATCH (+ 🛠️ hands-on exercise)](07-rest-apis-and-transactions/01-put-vs-patch.md) | L23/L26 |
| 25 | [Safe & Unsafe HTTP Methods](07-rest-apis-and-transactions/02-safe-and-unsafe-http-methods.md) | L26 |
| 26 | [@Transactional (all or nothing)](07-rest-apis-and-transactions/03-transactional.md) | L26 |

### 8️⃣ Custom Queries — `08-custom-queries/`
| # | Concept | Class |
|---|---|---|
| 27 | [JPQL (@Query)](08-custom-queries/01-jpql.md) | L26 |
| 28 | [Native Queries (nativeQuery = true)](08-custom-queries/02-native-query.md) | L26 |
| 29 | [Derived Query Methods ("No Query")](08-custom-queries/03-derived-query-methods.md) | L26 |
| 30 | [JPQL vs Native vs Derived — Which to Use?](08-custom-queries/04-jpql-vs-native-vs-derived.md) | L26 |

---

## 📒 One-Line Glossary

| Term | Definition |
|---|---|
| **Bean** | An object that Spring creates, stores and hands out (injects) for you. |
| **IoC Container** | Spring's "factory and warehouse" that creates and manages beans. |
| **Dependency Injection** | Spring gives a class the objects it needs instead of the class calling `new`. |
| **Controller** | Layer that receives HTTP requests and returns responses. |
| **Service** | Layer that holds business logic. |
| **Repository / DAO** | Layer that talks to the database. |
| **Lombok** | Library that generates boilerplate code (getters, setters, builders) at compile time. |
| **JDBC** | Java's low-level standard API for sending SQL to a database. |
| **PreparedStatement** | A precompiled SQL statement with `?` placeholders; faster on reuse and safe from SQL injection. |
| **ResultSet** | A cursor over the rows a `SELECT` returned. |
| **DDL / DML / DQL** | SQL that defines structure / changes data / reads data. |
| **ORM** | Object Relational Mapping: automatic conversion between Java objects and table rows. |
| **JPA** | Jakarta Persistence API: the *specification* (rules + annotations) for ORM in Java. |
| **Hibernate** | The most popular *implementation* of JPA. |
| **Spring Data JPA** | A Spring layer on top of JPA that generates repositories for you. |
| **Entity** | A Java class mapped to a database table (`@Entity`). |
| **Primary Key** | Column that uniquely identifies each row; never null. |
| **ddl-auto** | Setting that tells Hibernate what to do with your tables at startup. |
| **JpaRepository** | Interface you extend to get CRUD methods without writing any code. |
| **Upsert** | "Update if present, else insert": what `save()` does. |
| **Transaction** | A group of DB operations that succeed together or fail together. |
| **JPQL** | Query language that works with entities and fields, not tables and columns. |
| **Native Query** | Plain SQL sent to the database as-is. |
| **Derived Query** | A query Spring builds from the method name, e.g. `findByAgeBetween`. |

---

## 🧪 Suggested Practice Path

```mermaid
flowchart LR
    P1["Read 01 to 03<br/>Rebuild the JDBC version"] --> P2["Read 04 to 05<br/>Switch to JPA entities"]
    P2 --> P3["Read 06<br/>Replace JDBC repo with JpaRepository"]
    P3 --> P4["Read 07<br/>Finish the PATCH exercise"]
    P4 --> P5["Read 08<br/>Write one query in all 3 styles"]
```

Happy learning! 🚀
