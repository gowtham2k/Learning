# ResultSet & Manual Mapping (and Why It Hurts)

> **Class:** L23 · **Section:** 03-jdbc-basics · [⬅ Prev](02-jdbc-connection-and-statements.md) · [🏠 Index](../README.md) · [Next ➡](04-ddl-dml-dql.md)

## 📖 Definition
> A **ResultSet** is the table-like result of a `SELECT` query in JDBC. A **cursor** moves through it one row at a time. **Manual mapping** means writing code yourself that reads each column from a row and copies it into the fields of a Java object.

| Term | Definition |
|---|---|
| **ResultSet** | The rows returned by `executeQuery()`. |
| **Cursor** | A pointer to the current row. It starts **before** the first row. |
| **`next()`** | Moves the cursor to the next row. Returns `false` when there are no more rows. |
| **`getXxx(index)`** | Reads a column by **position** (1-based): `getInt(1)`. |
| **`getXxx("name")`** | Reads a column by **name**: `getString("name")`. |
| **`Enum.valueOf("TECH")`** | Converts the stored text back to an enum constant. |
| **Mapping** | Converting a DB row into a Java object (or the other way round). |

## 🧒 Explain Like I'm New
A ResultSet is like an **Excel sheet with your finger above the first row**. Each `next()` moves your finger down one row. Then you read the cells: "column 2 is the name, column 3 is the age ...", and you copy them by hand into a new `Employee` form.

That's fine for 7 columns. Now imagine 70 columns, and a teammate inserting a new column in the middle. You might copy **age into the id box**, and nothing warns you. 😬 That pain is exactly why **ORM** exists.

## 🗺️ Diagram

```mermaid
flowchart TD
    Q["executeQuery(SELECT ...)"] --> RS[ResultSet cursor before row 1]
    RS --> N{"rs.next()?"}
    N -- true --> R["read columns: getInt, getString ..."]
    R --> O["new Employee() + setters"]
    O --> L[add to list]
    L --> N
    N -- false --> DONE[return list]
```

## 💻 Example
Table column order: `id(1), name(2), age(3), department(4), employmentType(5), salary(6), joiningDate(7)`

**Get one employee (0 or 1 row)**
```java
public Employee getEmployee(Integer id) throws SQLException {
    PreparedStatement ps = getConnection().prepareStatement("SELECT * FROM employees WHERE id = ?");
    ps.setInt(1, id);
    ResultSet rs = ps.executeQuery();

    if (rs.next()) {                                   // 1 row found
        Employee e = new Employee();
        e.setId(rs.getInt("id"));
        e.setName(rs.getString("name"));
        e.setAge(rs.getInt("age"));
        e.setDepartment(Department.valueOf(rs.getString("department")));      // "TECH" -> TECH
        String type = rs.getString("employmentType");
        e.setEmploymentType(type == null ? null : EmploymentType.valueOf(type)); // null-safe
        e.setSalary(rs.getLong("salary"));
        e.setJoiningDate(new java.util.Date(rs.getDate("joiningDate").getTime())); // sql.Date -> util.Date
        return e;
    }
    return null;                                       // 0 rows
}
```

**Get all employees (many rows)**: same idea, but use `while (rs.next())` and add each object to a `List`.

### 🐞 The bug hidden in the class code
In class, `getEmployees()` read columns **by index**:
```java
int employeeId = resultSet.getInt(3);   // ❌ column 3 is AGE, not id
int age        = resultSet.getInt(1);   // ❌ column 1 is ID, not age
... resultSet.getDate(5) ...            // ❌ column 5 is employmentType (text)
Long salary    = resultSet.getLong(6);  // ✅ ok here
```
and `getEmployee()` used `getDate(6)` / `getLong(7)`, which swaps **salary** and **joiningDate**.

Result: an employee with `id=1, age=25` comes back as `id=25, age=1`. **No compile error, and maybe no runtime error.** It is a *"broken system that appears to work fine"*, which is exactly what the instructor wanted to show.

✅ Reading by **column name** (`getInt("age")`) is safer: if the column order changes, it still reads the right value.

### Why manual mapping doesn't scale

```mermaid
flowchart LR
    P1["Schema change: add / rename / remove column"] --> BAD[Mapping code breaks]
    P2[NULL values in DB] --> BAD
    P3[50+ attributes per table] --> BAD
    P4["Type conversions: enum, dates"] --> BAD
    BAD --> ORM["Solution: ORM (Hibernate)"]
```

| Pain | Example |
|---|---|
| Schema changes | Rename `employmentType` → `employment_type`, and every `getString("employmentType")` breaks at **runtime**. |
| NULLs | `EmploymentType.valueOf(null)` → `NullPointerException`. `getInt()` returns `0` for NULL (silently!). |
| Many attributes | Every new field means editing INSERT, SELECT and UPDATE code by hand. |
| Type conversion | `java.util.Date` ↔ `java.sql.Date`, enum ↔ String, all written by you. |

➡ Next big idea: let a framework do this mapping. See [What is ORM?](../04-orm-jpa-hibernate/01-what-is-orm.md)

## ⚠️ Common Mistakes & Gotchas
- **Forgetting `rs.next()`** before reading → `SQLException: Before start of result set`.
- **Column indexes start at 1**, not 0.
- **`getInt()` on a NULL column returns 0**, not null. Use `rs.getObject("age", Integer.class)` or `rs.wasNull()`.
- **`Enum.valueOf` is case-sensitive**: `"tech"` ≠ `TECH` → `IllegalArgumentException`.
- **Using `if` vs `while`:** `if` for 0–1 rows, `while` for many.

## 📝 From Your Notes (clarified)
Your PDF notes don't cover ResultSet directly. The lesson from class is: *manual mapping is error-prone and not scalable → ORM*. Your note "**ORM? – object relational mapping; Hibernate – ORM tool/framework**" is the answer to this pain.

## ✅ Quick Recap
- `executeQuery()` → `ResultSet`. Loop with `next()`.
- Read by index (1-based) or **by name** (safer).
- Convert types yourself: `Enum.valueOf`, `java.sql.Date` → `java.util.Date`.
- Wrong indexes give **silently wrong data**, which is the worst kind of bug.
- Manual mapping doesn't scale, and that's why ORM frameworks like Hibernate exist.

## 🧠 Check Yourself
1. What does `rs.getInt("age")` return if the age column is NULL?
<details><summary>Answer</summary><code>0</code>. Primitive getters can't return null. Check <code>rs.wasNull()</code> or use <code>getObject("age", Integer.class)</code>.</details>

2. Why is `getInt("id")` safer than `getInt(1)`?
<details><summary>Answer</summary>It doesn't depend on column order. If columns are added or reordered, the name still points to the right column.</details>

3. Name two problems of manual mapping that ORM solves.
<details><summary>Answer</summary>Any two: breaking on schema changes, lots of repetitive code for many fields, null handling, type conversions, silent column-index mistakes.</details>
