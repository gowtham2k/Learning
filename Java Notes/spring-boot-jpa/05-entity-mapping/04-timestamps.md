# @CreationTimestamp and @UpdateTimestamp

> **Class:** L24 / L25 · **Section:** 05-entity-mapping · [⬅ Prev](03-enumerated.md) · [🏠 Index](../README.md) · [Next ➡](05-relationships-intro.md)

## 📖 Definition
> **`@CreationTimestamp`** and **`@UpdateTimestamp`** are **Hibernate** annotations (`org.hibernate.annotations`) that fill a date/time field automatically. Hibernate sets the creation time **once, when the row is inserted**, and sets the update time **on every insert and update**.

| Term | Definition |
|---|---|
| **`@CreationTimestamp`** | Set when the entity is first saved (INSERT). Not changed afterwards |
| **`@UpdateTimestamp`** | Set on INSERT and refreshed on **every** UPDATE |
| **Audit columns** | Columns like `created_at` / `updated_at` that record *when* data changed |
| **PreparedStatement** | A pre-compiled SQL with `?` placeholders. Values are sent separately (safe + faster for repeated queries) |

## 🧒 Explain Like I'm New
Think of a **library card**:
- The **"issued on"** date is stamped once, when you get the card → `@CreationTimestamp`.
- The **"last updated"** stamp changes every time you change your address → `@UpdateTimestamp`.

Who holds the stamp? Not the library building (MySQL). It's the **librarian (Hibernate)** sitting in your application. The librarian looks at **their own watch** (the app server's clock), stamps the date, and then files the card in the cabinet (DB).

## 🗺️ Diagram
```mermaid
sequenceDiagram
    participant S as EmployeeService
    participant H as Hibernate (in your app JVM)
    participant DB as MySQL
    S->>H: save(employee) with createdAt = null
    Note over H: createdAt = now()<br/>updatedAt = now()<br/>(app server clock)
    H->>DB: insert into employees (..., created_at, updated_at) values (?, ?, ...)
    S->>H: save(employee with new salary)
    Note over H: updatedAt = now()<br/>createdAt unchanged
    H->>DB: update employees set salary=?, updated_at=? where id=?
```

## 💻 Example
```java
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity @Table(name = "employees")
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private Integer age;

    @CreationTimestamp
    private Date createdAt;   // column created_at

    @UpdateTimestamp
    private Date updatedAt;   // column updated_at
}
```
POST `/employees` with body `{ "name": "Piyush", "age": 25 }` (no dates sent!). The log shows:
```sql
Hibernate: insert into employees (age, created_at, department, employee_name, employment_type, salary, updated_at)
           values (?, ?, ?, ?, ?, ?, ?)
```
See `created_at` and `updated_at` **inside the INSERT column list**? That proves **Hibernate** is sending the values. MySQL is just storing what it receives.

### Compare: letting the DATABASE set the time
```sql
create table employees (
    ...
    created_at datetime default current_timestamp,
    updated_at datetime default current_timestamp on update current_timestamp
);
```
| | Hibernate `@CreationTimestamp` | DB `DEFAULT CURRENT_TIMESTAMP` |
|---|---|---|
| Who sets it | Hibernate, in the app | MySQL server |
| Clock / timezone used | App server's | DB server's |
| Rows inserted manually in SQL (Workbench) | ❌ Get **no** timestamp (null) | ✅ Get a timestamp |
| Visible in the INSERT statement | ✅ Yes | ❌ No |

### "Hibernate also uses prepared statements"
Every `?` above is a **PreparedStatement placeholder**, the same thing you wrote by hand in L21 (`statement.setInt(1, ...)`). Hibernate:
- builds the SQL **once** per entity and reuses it,
- sends values separately → protects against **SQL injection**,
- can **batch** several statements in one network call when configured, which reduces trips between the app server and the DB.

## ⚠️ Common Mistakes & Gotchas
- **Expecting MySQL to set these.** It doesn't. Rows inserted outside the app get `NULL`.
- **Timezone surprises**: the app server and DB server may be in different timezones. Many teams set the JVM / Hibernate timezone to UTC (`spring.jpa.properties.hibernate.jdbc.time_zone=UTC`).
- **PUT overwriting `createdAt` with null**: if the client sends a full object without `createdAt`, `save()` may write `null` over it. Fix with `@Column(updatable = false)` on `createdAt`, or by merging with the DB copy (see [PUT vs PATCH](../07-rest-apis-and-transactions/01-put-vs-patch.md)).
- **Portability**: these are **Hibernate-only**. The pure JPA alternative is `@PrePersist` / `@PreUpdate` callback methods.

## 📝 From Your Notes (clarified)
> *"@CreationTimeStamp? @UpdateTimeStamp?"*

`@CreationTimestamp` → set once at insert. `@UpdateTimestamp` → set at insert and refreshed on every update.

> *"created_at, updated_at =? Who will create this, hibernate. - these both are sent by hibernate, not added by sql server automatically. Its important for us to know who is doing which part."*

✅ Exactly right. The proof is that `created_at` and `updated_at` appear in the generated `INSERT` statement. Knowing "who does what" matters for timezones, for manual DB inserts, and when debugging.

> *"Hibernate will also executes the prepared statements, it also want to optimize on the network calls that we made from application server to the databases"*

✅ Correct. Hibernate always uses PreparedStatements (`?` placeholders) and can batch statements to reduce round trips.

## ✅ Quick Recap
- `@CreationTimestamp` = set once on insert. `@UpdateTimestamp` = set on every update.
- Both come from **Hibernate** (`org.hibernate.annotations`), not JPA.
- **Hibernate** fills the values using the app server clock and sends them in the INSERT/UPDATE.
- Manual SQL inserts won't get these values. Use DB defaults if you need that.
- Hibernate uses PreparedStatements under the hood.

## 🧠 Check Yourself
1. How can you prove that Hibernate, not MySQL, sets `created_at`?
<details><summary>Answer</summary>
With `spring.jpa.show-sql=true`, the logged INSERT includes `created_at` in its column list with a `?` value. Hibernate is sending it.
</details>

2. You update an employee's salary. Which timestamp changes?
<details><summary>Answer</summary>
Only `updatedAt`. `createdAt` stays the same.
</details>

3. A DBA inserts a row directly in MySQL Workbench. What will `created_at` be?
<details><summary>Answer</summary>
`NULL`, because Hibernate wasn't involved and the column has no DB default.
</details>
