# @Entity, @Id, @Table and @Column

> **Class:** L24 / L25 · **Section:** 05-entity-mapping · [⬅ Prev](../04-orm-jpa-hibernate/04-ddl-auto-modes.md) · [🏠 Index](../README.md) · [Next ➡](02-primary-key-generation.md)

## 📖 Definition
> An **entity** is a Java class that Hibernate maps to a database table. You mark it with **`@Entity`**, mark its primary key field with **`@Id`**, and you *can* customise the table and column names with **`@Table`** and **`@Column`**.

| Annotation | Definition |
|---|---|
| **`@Entity`** | "Hibernate, this class represents a table. Each object is one row." |
| **`@Id`** | Marks the **primary key** field. **Mandatory** for every entity |
| **`@Table(name = "...")`** | Optional. Sets the table name (and can define indexes). Default: derived from the class name |
| **`@Column(name = "...")`** | Optional. Sets the column name and options (`nullable`, `length`, `unique`). Default: derived from the field name |
| **Primary key (PK)** | A column whose value is **unique** and **not null** for every row. Used to find a row exactly |

## 🧒 Explain Like I'm New
Think of a **school register**:
- The **register book** = the table (`@Table`).
- Each **student line** = a row = one object.
- Each **column heading** (Name, Age) = `@Column`.
- The **roll number** = the primary key (`@Id`). Two students may share a name, but never a roll number. That's how the teacher finds *exactly* one student.

`@Entity` is the label on the cover that says "this is a register, please maintain it". Without it, Hibernate ignores the class completely.

## 🗺️ Diagram
```mermaid
flowchart LR
    subgraph JAVA["Employee.java"]
        E["@Entity + @Table(name='employees')"]
        I["@Id Integer id"]
        N["@Column(name='employee_name') String name"]
        C["Date createdAt"]
    end
    subgraph SQL["MySQL table: employees"]
        T["employees"]
        PK["id  (PRIMARY KEY)"]
        CN["employee_name"]
        CA["created_at"]
    end
    E --> T
    I --> PK
    N --> CN
    C -->|"camelCase to snake_case"| CA
```

## 💻 Example
```java
@Entity                               // map this class to a table
@Table(name = "employees")            // table name "employees" (default would be "employee")
public class Employee {

    @Id                                // primary key - REQUIRED
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "employee_name", length = 100, nullable = false)
    private String name;               // column: employee_name

    private Integer age;               // no @Column -> column "age"

    @Enumerated(EnumType.STRING)
    private Department department;     // column "department"

    private EmploymentType employmentType; // column "employment_type"  (camelCase -> snake_case)

    private Integer salary;

    @CreationTimestamp
    private Date createdAt;            // column "created_at"

    // getters & setters (or Lombok @Getter @Setter)
}
```
SQL that Hibernate generates (`ddl-auto=update`, `show-sql=true`):
```sql
create table employees (
    id integer not null auto_increment,
    age integer,
    created_at datetime(6),
    department enum ('ACCOUNTS','HR','OPERATIONS','PRODUCT','SALES','TECH'),
    employee_name varchar(100) not null,
    employment_type tinyint,
    salary integer,
    primary key (id)
)
```

### Default naming rule (Spring Boot)
Spring Boot's naming strategy converts **camelCase → snake_case**:

| Java | Table / column |
|---|---|
| class `Employee` (no `@Table`) | `employee` |
| `createdAt` | `created_at` |
| `employmentType` | `employment_type` |
| `joiningDate` | `joining_date` |

### Java type → MySQL type (typical with Hibernate 6)
| Java | MySQL column |
|---|---|
| `Integer` / `int` | `integer` |
| `Long` / `long` | `bigint` |
| `String` | `varchar(255)` (change with `@Column(length=...)`) |
| `java.util.Date` | `datetime(6)` |
| `Boolean` | `bit` |
| enum | depends on `@Enumerated`: `tinyint` for ORDINAL, `enum(...)`/`varchar` for STRING → [see Enumerated](03-enumerated.md) |

### `@Entity` vs `@Component`
In class, `Employee` had **both**:
```java
@Entity
@Component   // ❌ not needed
public class Employee { ... }
```
| | `@Component` | `@Entity` |
|---|---|---|
| Who reads it? | **Spring** | **Hibernate** |
| Purpose | Create **one shared bean** (singleton) at startup to inject elsewhere | Map class to a **table** |
| How many objects? | Usually 1 | One per row / per request (made by Hibernate or Jackson) |

An `Employee` is **data**, not a service. Hibernate and Jackson create new `Employee` objects themselves, so `@Component` adds nothing. Remove it.

## ⚠️ Common Mistakes & Gotchas
- **No `@Id`** → startup error: `No identifier specified for entity: Employee`.
- **Hyphen in column name**: class code used `@Column(name = "employee-name")`. In MySQL, `-` is the **minus** operator, so the name needs backtick quoting and can break SQL. Use **`employee_name`**.
- **Forgetting the no-arg constructor.** JPA requires one (public or protected). Lombok's `@AllArgsConstructor` alone removes the default one, so add `@NoArgsConstructor` too.
- **Using reserved words** as table/column names (`order`, `user`, `group`) → SQL errors. Rename with `@Table`/`@Column`.
- **Expecting `@Table` to rename an existing table** under `ddl-auto=update`. It creates a **new** table instead.

## 📝 From Your Notes (clarified)
> *"@Entity?"*

It tells Hibernate: "create/maintain a table for this class, and treat each object as one row."

> *"Every entity needs an ID" · "For hibernate defining a primary key is must"*

✅ Correct. Plain SQL does **not** force a PK, but a PK is strongly recommended: it's unique, can't be null, and the DB automatically creates an **index** on it, so lookups by id are fast. **Hibernate requires** `@Id`, because it needs a way to identify each row for update and delete.

> *"@Table - we can provide the table name if not hibernate will create it as like the model class name"*

✅ Yes. Note that Spring Boot also converts it to snake_case (e.g. `EmployeeDetails` → `employee_details`).

> *"@Column - by default hibernate keeps the column name as like in variables"*

Almost. It's the variable name **converted to snake_case** (`createdAt` → `created_at`).

## ✅ Quick Recap
- `@Entity` = class ↔ table. `@Id` = primary key, **required**.
- `@Table` / `@Column` are optional, for custom names and constraints.
- Default names: camelCase → snake_case.
- Don't put `@Component` on entities. Spring beans and entities are different things.
- Avoid hyphens and reserved words in table/column names.

## 🧠 Check Yourself
1. Which column name will Hibernate use for the field `joiningDate` with no `@Column`?
<details><summary>Answer</summary>
`joining_date`.
</details>

2. Is a primary key mandatory in MySQL? In Hibernate?
<details><summary>Answer</summary>
MySQL: optional (but recommended: unique, not null, auto-indexed). Hibernate: mandatory. Every `@Entity` needs an `@Id`.
</details>

3. Why is `@Component` on `Employee` pointless?
<details><summary>Answer</summary>
`@Component` creates one Spring-managed singleton bean. Entities are data objects created per row/request by Hibernate or Jackson, so nobody uses that bean.
</details>
