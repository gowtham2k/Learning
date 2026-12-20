# AUTO_INCREMENT in MySQL

> **Class:** L23 · **Section:** 03-jdbc-basics · [⬅ Prev](04-ddl-dml-dql.md) · [🏠 Index](../README.md) · [Next ➡](../04-orm-jpa-hibernate/01-what-is-orm.md)

## 📖 Definition
> **AUTO_INCREMENT** is a MySQL column property that **automatically generates a unique number** for each new row. The new value is **the highest value the counter has reached so far + 1**.

| Term | Definition |
|---|---|
| **AUTO_INCREMENT counter** | A number that MySQL keeps per table and uses for the next id. |
| **Primary key (PK)** | A column that uniquely identifies each row. It can't be NULL and can't repeat. |
| **Duplicate key error** | Inserting a PK value that already exists → `Duplicate entry '1' for key 'PRIMARY'`. |
| **Gap** | A missing number in the id sequence (e.g. 1, 2, 4), usually caused by deletes or failed inserts. |

## 🧒 Explain Like I'm New
Think of the **token machine at a bank**. You press the button and get token 101, the next person gets 102, and so on.
- If token 102 leaves without being served (a **delete**), the machine does **not** give 102 again. The next person gets 103.
- If someone writes "500" on a token by hand (a **manual id**), the machine jumps ahead: the next token is 501.
- Why not reuse 102? The machine would have to search for free numbers every time. That is slow and risky (two people could get the same number). Always going **forward** is fast and safe.

## 🗺️ Diagram

```mermaid
flowchart TD
    A[INSERT without id] --> B{Counter value}
    B --> C["id = counter, counter = counter + 1"]
    D["INSERT with manual id = 10"] --> E{"10 >= counter?"}
    E -- yes --> F[counter becomes 11]
    E -- no --> G["counter unchanged (10 must be free, else duplicate key)"]
    H[DELETE row] --> I[counter NOT reduced]
```

## 💻 Example
```sql
CREATE TABLE employees (
    id   INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50)
);

INSERT INTO employees(name) VALUES ('A');          -- id 1
INSERT INTO employees(name) VALUES ('B');          -- id 2
INSERT INTO employees(name) VALUES ('C');          -- id 3
DELETE FROM employees WHERE id = 3;                -- 3 removed
INSERT INTO employees(name) VALUES ('D');          -- id 4  (NOT 3!)
INSERT INTO employees(id, name) VALUES (10, 'E');  -- manual id 10
INSERT INTO employees(name) VALUES ('F');          -- id 11
INSERT INTO employees(id, name) VALUES (5, 'G');   -- manual id 5 (free -> OK)
INSERT INTO employees(name) VALUES ('H');          -- id 12 (counter didn't go back)
INSERT INTO employees(id, name) VALUES (2, 'X');   -- ❌ Duplicate entry '2' for key 'PRIMARY'
```

| Step | Action | id given | Counter after |
|---|---|---|---|
| 1 | insert A | 1 | 2 |
| 2 | insert B | 2 | 3 |
| 3 | insert C | 3 | 4 |
| 4 | delete 3 | – | 4 |
| 5 | insert D | **4** | 5 |
| 6 | insert id=10 | 10 | 11 |
| 7 | insert F | **11** | 12 |
| 8 | insert id=5 | 5 | 12 |
| 9 | insert H | **12** | 13 |

**From Java (JDBC):** just leave `id` out of the INSERT:
```java
String sql = "INSERT INTO employees(name, age) VALUES (?, ?)";   // no id column
```

**With JPA/Hibernate**, the same MySQL feature is used by:
```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL AUTO_INCREMENT generates the id
private Integer id;
```
➡ More in [Primary Key Generation](../05-entity-mapping/02-primary-key-generation.md).

## ⚠️ Common Mistakes & Gotchas
- **Expecting ids with no gaps.** Deletes, rollbacks and failed inserts all leave gaps. That's normal. Never use the id as a "count of rows".
- **Mixing manual ids with auto ids** can cause duplicate key errors later, or a big jump in the counter.
- **Client-side ids (the L21 code):** the client sent `id` in the JSON. If two clients send the same id → duplicate key. If they forget it and you use `int` → it defaults to `0`. The first insert works, the second fails. Let the DB generate ids instead.
- **`TRUNCATE TABLE` resets the counter to 1. `DELETE FROM` does not.**

## 📝 From Your Notes (clarified)
> *"Id is not passed, that means sql server will generate it while using @Id @GeneratedValue(strategy=GenerationType.IDENTITY)"*

✅ Correct. `IDENTITY` hands the job to MySQL's **AUTO_INCREMENT**. Hibernate sends the INSERT **without** an id, and MySQL fills it in.

## ✅ Quick Recap
- AUTO_INCREMENT gives **highest-so-far + 1**.
- Deleted ids are **never reused**. Gaps are normal.
- A manual id larger than the counter moves the counter forward.
- Going forward only is **fast** and avoids **duplicate key** errors.
- JPA's `GenerationType.IDENTITY` uses this feature.

## 🧠 Check Yourself
1. Rows with ids 1, 2, 3 exist. You delete 3 and insert a new row. What id does it get?
<details><summary>Answer</summary><b>4</b>. The counter doesn't go back after a delete.</details>

2. You insert a row with manual id 50 into a table whose counter is at 6. What id does the next auto row get?
<details><summary>Answer</summary><b>51</b>. The counter moves forward past the highest value used.</details>

3. Why doesn't MySQL fill the gaps?
<details><summary>Answer</summary>Searching for free numbers would be slow and risky with many concurrent inserts. Moving forward only is fast and guarantees no duplicates.</details>
