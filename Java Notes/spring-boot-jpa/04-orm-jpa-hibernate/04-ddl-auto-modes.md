# Hibernate `ddl-auto` Modes

> **Class:** L24 · **Section:** 04-orm-jpa-hibernate · [⬅ Prev](03-spring-boot-jpa-setup.md) · [🏠 Index](../README.md) · [Next ➡](../05-entity-mapping/01-entity-id-table-column.md)

## 📖 Definition
> **`spring.jpa.hibernate.ddl-auto`** is the setting that tells Hibernate **what to do with the database tables at startup**: nothing, only check them, update them, or drop and recreate them, based on your `@Entity` classes.

| Term | Definition |
|---|---|
| **DDL (Data Definition Language)** | SQL that changes **structure**: `CREATE TABLE`, `ALTER TABLE`, `DROP TABLE`, `CREATE INDEX` |
| **Schema** | The structure of your tables: names, columns, types, keys |
| **Schema migration tool** | A tool like **Flyway** or **Liquibase** that applies versioned, reviewed SQL scripts to change the schema safely |

## 🧒 Explain Like I'm New
Think of your `@Entity` classes as the **architect's blueprint**, and the database tables as the **actual building**. `ddl-auto` is your instruction to the builder (Hibernate) every morning:

| Mode | Instruction to the builder |
|---|---|
| `none` | "Don't touch the building." |
| `validate` | "Walk around and check the building matches the blueprint. If not, refuse to open." |
| `update` | "If the blueprint has a new room, build it. **Never demolish anything.**" |
| `create` | "Demolish the building and build it fresh from the blueprint." (furniture = data is lost!) |
| `create-drop` | "Build fresh now, and demolish it again when we close tonight." |
| `create-only` | "Build only what's missing; never alter or demolish." (rarely used) |

## 🗺️ Diagram
**Which mode should I use?**
```mermaid
flowchart TD
    A["Which ddl-auto?"] --> B{"Is it a quick test<br/>with H2 / throwaway DB?"}
    B -- Yes --> C["create-drop"]
    B -- No --> D{"Learning / local dev,<br/>want tables auto-made?"}
    D -- Yes --> E["update"]
    D -- No --> F{"Production?"}
    F -- Yes --> G["validate or none<br/>+ Flyway / Liquibase"]
    F -- No --> E
```

## 💻 Example

### All modes at a glance
| Value | What it does | Deletes data? | Use where |
|---|---|---|---|
| `none` | Nothing | ❌ No | Production (with migration tools) |
| `validate` | Checks tables match entities. Fails startup if not | ❌ No | Production / staging |
| `update` | Creates missing tables & columns, **never drops** | ❌ No | Learning, local dev (used in class) |
| `create-only` | Creates tables only; no updates, no drops | ❌ No | Rare |
| `create` | **Drops** existing tables, then creates them | ⚠️ **Yes**, on every start | Tests, demos |
| `create-drop` | Like `create`, **and drops** at shutdown | ⚠️ **Yes** | Unit/integration tests |

**Defaults if you don't set it:**
- **MySQL, PostgreSQL** (non-embedded) → `none`. That's why in class the table was **not created** until the property was added!
- **H2, HSQL, Derby** (embedded / in-memory) → `create-drop`.

### What `update` does in practice
```java
@Entity @Table(name = "employees")
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private Integer age;    // <-- suppose you ADD this field later
}
```
On next startup with `update`, Hibernate runs:
```sql
alter table employees add column age integer
```
Now suppose you **rename** `name` → `fullName`:
```sql
alter table employees add column full_name varchar(255)
-- the old "name" column is NOT dropped; old data stays there
```
You end up with **both** columns. Hibernate doesn't know it was a rename.

### What `create` does
```sql
drop table if exists employees
create table employees (id integer not null auto_increment, ...)
-- all your previous employee rows are gone!
```

## ⚠️ Common Mistakes & Gotchas
- **Forgetting the property with MySQL** → default `none` → "Table 'employees' doesn't exist".
- **Leaving `create` on by accident** → every restart wipes your data.
- **Expecting `update` to rename or delete columns.** It won't. It only **adds**.
- **`update` cannot do everything**, e.g. changing a column type safely or adding NOT NULL to existing rows. That's why careful data modeling matters.
- **Using `update` in production.** Real teams use `validate`/`none` + Flyway/Liquibase, so every schema change is reviewed and versioned.

## 📝 From Your Notes (clarified)
> *"Spring.jpa.hibernate-ddl-auto=?? Update - this is the most used value"*

✅ `update` is the most used value **in learning and local development**. In production, `validate` or `none` is safer.

> *"Hibernate does not delete anything, neither table, column nor the data"*

⚠️ This is true **only for `update`** (and `validate`/`none`/`create-only`). With **`create`** and **`create-drop`**, Hibernate **does drop tables and all data**. So "Hibernate never deletes" depends on the mode.

> *"Is hibernate ddl or dml?"*

**Both.** `ddl-auto` makes Hibernate run **DDL** (`create table`, `alter table`) at startup. Your `save()`, `delete()` and `findById()` calls make it run **DML/DQL** (`insert`, `update`, `delete`, `select`) at runtime.

## ✅ Quick Recap
- `ddl-auto` controls what Hibernate does to tables at startup.
- `update` = add missing tables/columns, never drop. Good for learning.
- `create` / `create-drop` = **drop and recreate**, data lost.
- Default is `none` for MySQL and `create-drop` for embedded H2.
- Production: `validate` / `none` + migration tool (Flyway/Liquibase).

## 🧠 Check Yourself
1. You connect to MySQL, write an `@Entity`, but no table appears. You didn't set `ddl-auto`. Why?
<details><summary>Answer</summary>
For a non-embedded DB like MySQL the default is `none`, so Hibernate does no DDL. Set `spring.jpa.hibernate.ddl-auto=update`.
</details>

2. With `update`, you rename field `salary` to `monthlySalary`. What happens in the table?
<details><summary>Answer</summary>
A new column `monthly_salary` is added. The old `salary` column (and its data) remains. `update` never drops or renames columns.
</details>

3. Which modes delete existing data?
<details><summary>Answer</summary>
`create` (on every startup) and `create-drop` (on startup and at shutdown).
</details>
