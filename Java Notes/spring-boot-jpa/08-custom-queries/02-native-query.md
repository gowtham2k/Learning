# Native Query

> **Class:** L26 · **Section:** 08-custom-queries · [⬅ Prev](01-jpql.md) · [🏠 Index](../README.md) · [Next ➡](03-derived-query-methods.md)

## 📖 Definition
> A **native query** is a plain SQL query, written in your database's own dialect (MySQL here), that you put in `@Query(..., nativeQuery = true)`. Hibernate does **not** parse or translate it. It sends the SQL to the database as it is, then maps the returned rows onto your entity.

| Term | Definition |
|---|---|
| **`nativeQuery = true`** | The flag on `@Query` that says "this is real SQL, not JPQL". |
| **Table / column names** | Native SQL uses the **database** names (`employees`, `salary`, `department`), not Java names. |
| **Runtime error** | An error that appears only when the method actually runs, for example when someone calls the API. |
| **Database-specific (dialect)** | SQL syntax that works on one database (MySQL) but may not work on another (PostgreSQL, Oracle). |

## 🧒 Explain Like I'm New
In the previous lesson, the librarian (Hibernate) translated your JPQL request into the back room's language.

With a **native query**, you say: *"Thanks, librarian, but I'll talk to the back room myself."* You write the exact SQL that MySQL speaks. The librarian simply passes your note through, without reading it. When the rows come back, the librarian turns them into `Employee` objects for you.

That gives you two things:
- **Freedom.** You can use any MySQL feature you like.
- **Risk.** Nobody checks your note in advance. If it has a mistake, you find out only when it runs.

## 🗺️ Diagram

```mermaid
flowchart LR
    A["Native SQL in @Query<br/>nativeQuery = true"] --> B["Hibernate<br/>(no parsing, passes it through)"]
    B --> C[("MySQL<br/>runs SQL as written")]
    C --> D["Rows with columns"]
    D --> E["Hibernate maps columns<br/>to Employee fields by name"]
    E --> F["List of Employee"]
```

What happens if you **forget** `nativeQuery = true`:

```mermaid
flowchart TD
    Q["@Query select * from employees ..."] --> F{"nativeQuery = true?"}
    F -->|Yes| OK["Sent to MySQL as-is - works"]
    F -->|No| P["Hibernate parses it as JPQL"]
    P --> ERR["App FAILS TO START<br/>employees is not an entity, star not allowed"]
```

## 💻 Example

**From class:** find all employees in a department with salary above a given value.
```java
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    // Real MySQL SQL: table "employees", columns "department" and "salary"
    @Query(value = "select * from employees where department = ?1 and salary > ?2",
           nativeQuery = true)
    List<Employee> getEmployees(String department, Long salary);
}
```

Calling it:
```java
List<Employee> techRich = employeeRepository.getEmployees("TECH", 50000L);
```

SQL that runs on MySQL. It is exactly what you wrote, with the `?` values filled in:
```sql
select * from employees where department = 'TECH' and salary > 50000
```

**Why does passing the string `"TECH"` work?** In the entity, `department` uses `@Enumerated(EnumType.STRING)`, so MySQL stores the text `TECH` in that column. Your native SQL compares text with text, so it matches.
⚠️ `employmentType` uses `EnumType.ORDINAL`. That column stores **numbers** (0, 1, 2), so in native SQL you would have to compare it with `0` or `1`, not `'FULL_TIME'`.

**A runtime error example.** Suppose there is a typo in the native SQL:
```java
@Query(value = "select * from employes where salary > ?1", nativeQuery = true)  // "employes"
```
- The app **starts fine**, because nobody checked the SQL.
- The first time someone calls the API, you get something like:
```
java.sql.SQLSyntaxErrorException: Table 'employee_jpa_82.employes' doesn't exist
```

## ⚠️ Common Mistakes & Gotchas
- **Forgetting `nativeQuery = true`.** Hibernate then treats the SQL as JPQL, and startup fails.
- **Using Java names in native SQL.** `createdAt` will not work. Use the real column name, `created_at`.
- **Bugs show up late.** Mistakes appear only at runtime, so test every native query.
- **Locked to one database.** MySQL-only syntax (for example `LIMIT`, backtick quoting, MySQL date functions) may break if you move to PostgreSQL or Oracle.
- **Column names must match.** For `select *` to map back to `Employee`, the returned column names must match what the entity expects. If you rename a column only in the DB, the mapping breaks.
- **Enums stored as ORDINAL** need numbers, not names, in native SQL.

**When should you use native queries?**
- The SQL is complex (window functions, CTEs, unusual joins) and hard or impossible in JPQL.
- You need a database-specific feature (for example MySQL full-text search).
- You want to hand-tune a slow query for performance.

## 📝 From Your Notes (clarified)
> *"Native query: nativeQuery = true -> we need to make this flag as true to write the native queries. Otherwise jpa will treat this as jpa query and will give errors"*

✅ Correct. Without the flag, it is parsed as JPQL and fails at startup.

> *"Hibernate does not recognize star, then how come it execute select \* in native query?"*

💡 **Answer:** With `nativeQuery = true`, **Hibernate never reads the query**. It just hands the string to MySQL, and **MySQL** understands `*` perfectly. Hibernate's only job afterwards is to take the returned columns (`id`, `age`, `salary`, …) and put them into `Employee` fields by matching column names. The "no `*`" rule belongs to **JPQL**, not to SQL.

## ✅ Quick Recap
- `@Query(value = "...", nativeQuery = true)` = real SQL, sent to the DB unchanged.
- Use **table and column** names (`employees`, `created_at`), not Java names.
- `select *` works because MySQL runs it, not Hibernate.
- Errors appear **at runtime**, not at startup, so test carefully.
- Ties your code to one database's SQL dialect.

## 🧠 Check Yourself
1. JPQL can't use `*`. Why can a native query use it?
<details><summary>Answer</summary>
Hibernate doesn't parse native queries. MySQL runs them, and MySQL understands `*`. Hibernate only maps the returned columns onto the entity.
</details>

2. You remove `nativeQuery = true` from `select * from employees where salary > ?1`. What happens?
<details><summary>Answer</summary>
Hibernate treats it as JPQL. `employees` is not an entity name and `*` isn't valid JPQL, so the app fails to start.
</details>

3. Why is `where employment_type = 'INTERN'` wrong for the class's Employee entity?
<details><summary>Answer</summary>
`employmentType` uses `@Enumerated(EnumType.ORDINAL)`, so the column stores numbers (FULL_TIME=0, INTERN=1, CONTRACT=2). You would have to write `employment_type = 1`.
</details>
