# SQL Command Types: DDL, DML, DQL (+ DCL, TCL)

> **Class:** L23 / L24 · **Section:** 03-jdbc-basics · [⬅ Prev](03-resultset-and-manual-mapping.md) · [🏠 Index](../README.md) · [Next ➡](05-auto-increment.md)

## 📖 Definition
> SQL commands are grouped by **what they act on**. **DDL** changes the *structure* (tables, indexes). **DML** changes the *data* (rows). **DQL** *reads* data.

| Type | Full form | Definition | Commands |
|---|---|---|---|
| **DDL** | Data Definition Language | Creates or changes the **structure / schema** | `CREATE TABLE`, `ALTER TABLE`, `DROP TABLE`, `CREATE INDEX`, `DROP INDEX`, `DROP DATABASE`, `TRUNCATE` |
| **DML** | Data Manipulation Language | Adds, changes or removes **rows** | `INSERT`, `UPDATE`, `DELETE` |
| **DQL** | Data Query Language | **Reads** rows | `SELECT` |
| **DCL** | Data Control Language | Gives or removes **permissions** | `GRANT`, `REVOKE` |
| **TCL** | Transaction Control Language | Controls **transactions** | `COMMIT`, `ROLLBACK`, `SAVEPOINT` |

> Some books put `SELECT` inside DML. Your class treats it separately as DQL, and both views are common.

## 🧒 Explain Like I'm New
Think of a **school register (notebook)**:
- **DDL** = designing the notebook: drawing the columns "Roll No / Name / Age", adding a new column "Phone", tearing the page out. → *the shape*
- **DML** = writing students into the rows, correcting a name, striking a student out. → *the content*
- **DQL** = **reading** the register: "Who is older than 15?"
- **DCL** = deciding who is **allowed** to read or write the register.
- **TCL** = "Save my changes" (commit) or "Undo everything since morning" (rollback).

## 🗺️ Diagram

```mermaid
flowchart TD
    SQL[SQL Commands] --> DDL["DDL - structure"]
    SQL --> DML["DML - rows"]
    SQL --> DQL["DQL - read"]
    SQL --> DCL["DCL - permissions"]
    SQL --> TCL["TCL - transactions"]
    DDL --> D1["CREATE / ALTER / DROP"]
    DML --> M1["INSERT / UPDATE / DELETE"]
    DQL --> Q1[SELECT]
    DCL --> C1["GRANT / REVOKE"]
    TCL --> T1["COMMIT / ROLLBACK"]
```

**Which JDBC method for which type?**
```mermaid
flowchart LR
    A[DDL] --> E1["execute()"]
    B[DML] --> E2["executeUpdate() -> rows affected"]
    C[DQL] --> E3["executeQuery() -> ResultSet"]
```

## 💻 Example
```sql
-- DDL: structure
CREATE TABLE IF NOT EXISTS employees (id INT PRIMARY KEY, name VARCHAR(50), age INT);
ALTER TABLE employees ADD COLUMN salary BIGINT;
CREATE INDEX idx_emp_age ON employees(age);

-- DML: data
INSERT INTO employees (id, name, age) VALUES (1, 'Piyush', 25);
UPDATE employees SET age = 26 WHERE id = 1;
DELETE FROM employees WHERE id = 1;

-- DQL: read
SELECT * FROM employees WHERE age > 20;
```

```java
stmt.execute("CREATE TABLE IF NOT EXISTS employees(...)");          // DDL
int rows = ps.executeUpdate();                                        // DML (INSERT/UPDATE/DELETE)
ResultSet rs = ps.executeQuery();                                     // DQL (SELECT)
```

### Hibernate does all of them
| Hibernate action | SQL type it produces |
|---|---|
| `spring.jpa.hibernate.ddl-auto=update` creates/alters tables at startup | **DDL** |
| `repository.save(e)` / `deleteById(id)` | **DML** (`insert` / `update` / `delete`) |
| `findById`, `findAll`, `@Query("select ...")` | **DQL** (`select`) |

## ⚠️ Common Mistakes & Gotchas
- **`executeQuery()` with INSERT** → error ("Statement.executeQuery() cannot issue statements that do not produce result sets"). Use `executeUpdate()`.
- **`DELETE` vs `TRUNCATE` vs `DROP`:** `DELETE` removes rows (DML, can use WHERE, can roll back). `TRUNCATE` empties the table (DDL, fast, no WHERE). `DROP` removes the whole table.
- **`DELETE`/`UPDATE` without `WHERE`** changes **every** row. Always double-check.
- **DDL usually auto-commits** in MySQL, so you can't roll back a `DROP TABLE` inside a transaction.

## 📝 From Your Notes (clarified)
> *"Is hibernate ddl or dml?"*

✅ **Both, and DQL too.**
- With `ddl-auto` set (e.g. `update`), Hibernate runs **DDL** at startup (`create table`, `alter table ... add column`).
- When you call `save()`/`delete()`, it runs **DML** (`insert`, `update`, `delete`).
- When you call `findById()`/`findAll()`, it runs **DQL** (`select`).
Turn on `spring.jpa.show-sql=true` and you'll see all three kinds in the console.

## ✅ Quick Recap
- **DDL** = structure (CREATE/ALTER/DROP). **DML** = rows (INSERT/UPDATE/DELETE). **DQL** = SELECT.
- DCL = permissions, TCL = commit/rollback.
- JDBC: `execute()` for DDL, `executeUpdate()` for DML, `executeQuery()` for DQL.
- Hibernate generates all of them for you.

## 🧠 Check Yourself
1. Is `CREATE INDEX` DDL or DML?
<details><summary>Answer</summary>DDL. It changes the structure (it adds an index), not the rows.</details>

2. Which JDBC method would you use for `UPDATE employees SET age = 30 WHERE id = 2`?
<details><summary>Answer</summary><code>executeUpdate()</code>. It returns the number of rows changed.</details>

3. Your app starts and the console shows `create table employees (...)`. Who ran it and what type is it?
<details><summary>Answer</summary>Hibernate, because <code>ddl-auto</code> is set. It is a DDL command.</details>
