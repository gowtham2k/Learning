# Primary Key Generation (@GeneratedValue) and `int` vs `Integer`

> **Class:** L24 / L25 · **Section:** 05-entity-mapping · [⬅ Prev](01-entity-id-table-column.md) · [🏠 Index](../README.md) · [Next ➡](03-enumerated.md)

## 📖 Definition
> **`@GeneratedValue`** tells JPA that the primary key value should be **generated automatically** instead of being sent by the client. The **`strategy`** decides *who* generates it: the database or Hibernate.

| Strategy | Definition |
|---|---|
| **`IDENTITY`** | The **database** generates the id using its auto-increment column (`AUTO_INCREMENT` in MySQL). Hibernate just reads it back after the INSERT |
| **`AUTO`** (default) | Hibernate **chooses** a strategy for the DB. With Hibernate 6 / Spring Boot 3 on MySQL it uses a **sequence table** (`employees_seq`) that Hibernate manages |
| **`SEQUENCE`** | Uses a DB sequence object (Oracle, PostgreSQL). Emulated with a table on MySQL |
| **`TABLE`** | Uses a separate table to hold counters (old, slow, rarely used) |
| **Sequence table** | A tiny table with one column `next_val` that stores "the next id to hand out" |

## 🧒 Explain Like I'm New
Picture a **bakery token system**.
- **IDENTITY**: the **token machine is at the counter** (the DB). You walk up, it prints the next number. You only know your number *after* you reach the counter (after the INSERT).
- **AUTO (sequence table)**: Hibernate keeps its **own notebook** (`employees_seq`) with "next number = 7". Before going to the counter it reads the notebook, takes 7, writes 8, then goes to the counter already holding its number. That's one extra trip (and the notebook is locked while it writes).

Problem with the notebook: if someone **walks in through the back door** (inserts a row manually in MySQL Workbench with id 7), the notebook doesn't know. Next time Hibernate hands out 7 → 💥 **duplicate key error**.

## 🗺️ Diagram

**IDENTITY: the DB generates the id**
```mermaid
sequenceDiagram
    participant App as Hibernate
    participant DB as MySQL
    App->>DB: insert into employees (name, age) values (?, ?)
    DB-->>App: generated id = 5 (AUTO_INCREMENT)
    Note over App: sets employee.id = 5
```

**AUTO (Hibernate 6 on MySQL): Hibernate generates the id from a sequence table**
```mermaid
sequenceDiagram
    participant App as Hibernate
    participant DB as MySQL
    App->>DB: select next_val from employees_seq for update
    DB-->>App: next_val = 1
    App->>DB: update employees_seq set next_val = 51
    Note over App: id = 1 (ids 1..50 reserved in memory)
    App->>DB: insert into employees (id, name, age) values (1, ?, ?)
```

## 💻 Example
```java
@Entity @Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // DB auto_increment
    private Integer id;
}

@Entity
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)     // Hibernate sequence table "book_seq"
    private int id;   // class used int - see the section below for why Integer is better
}
```
Tables you'll see in MySQL with `AUTO`:
```text
employees      book       employees_seq (next_val)    book_seq (next_val)
```
- **Spring Boot 3 / Hibernate 6**: one sequence table **per entity** (`employees_seq`, `book_seq`).
- **Spring Boot 2.x / Hibernate 5**: one **global** `hibernate_sequence` table for **all** entities → every insert in every table locks the same row → slower under load.

> 📌 **Why does `next_val` jump by 50?** Hibernate 6 uses a "pooled" optimizer (`allocationSize = 50`). It reserves 50 ids in one trip and hands them out from memory, which saves network calls. Gaps after a restart are **normal**.

### IDENTITY vs AUTO, trade-offs from class
| | IDENTITY | AUTO (sequence table on MySQL) |
|---|---|---|
| Who generates | MySQL | Hibernate |
| Extra DB calls | None | Read + update of `*_seq` (with a lock) |
| Manual inserts in DB | Safe, MySQL tracks the counter | Risky, the seq table doesn't know → duplicate key |
| Batch inserts | Hibernate can't batch (needs each id back) | Can batch |
| Common choice for MySQL | ✅ Yes | OK, but be aware of the above |

### `int` vs `Integer` for the id
```java
private int id;      // default value 0
private Integer id;  // default value null
```
| Situation | `int id` | `Integer id` |
|---|---|---|
| Client forgets to send id, **no** `@GeneratedValue` | id silently = **0**. 1st insert works with id 0, 2nd insert → **duplicate key** error. The bug is hidden at first | id = **null** → fails **immediately** (JDBC `setInt(null)` → NullPointerException when unboxing; Hibernate → "ids for this class must be manually assigned before calling save()") |
| With `@GeneratedValue` | Works (0 is treated as "new") | Works. **null is exactly how Hibernate knows "this is new, generate an id"** |
| Meaning | "0" might look like a real id | "null" clearly means "no id yet" |

👉 **Prefer wrapper types (`Integer`, `Long`) for ids.** They can represent "no value yet", and mistakes show up early.

## ⚠️ Common Mistakes & Gotchas
- **Sending an `id` in the POST body** with IDENTITY: Hibernate may treat it as an **update** (merge) instead of an insert. Let the DB generate it.
- **Inserting rows by hand** while using AUTO → duplicate keys later.
- **Panicking about gaps** in ids (1, 2, 51...). Gaps are fine. Ids are identifiers, not counters.
- **Deleting rows doesn't reuse ids.** MySQL's auto-increment keeps going up ([see Auto Increment](../03-jdbc-basics/05-auto-increment.md)).

## 📝 From Your Notes (clarified)
> *"@GeneratedValue(strategy = GenerationType.IDENTITY) // IDENTITY means the underlying server generates an auto incremented key and associate it with id column" · "'Identity' and 'auto' are important and generally used"*

✅ Correct. IDENTITY = MySQL does it. AUTO = Hibernate picks; on MySQL with Boot 3 that means Hibernate-managed `*_seq` tables.

> *"Id is not passed, that means sql server will generate it while using @Id @GeneratedValue(strategy=GenerationType.IDENTITY)"*

✅ Yes.

> *"If we use int ... the default value will be 0, for 1st time it will execute, on 2nd time we will get duplicate key error. If we use Integer, for the 1st time alone we will get null pointer exception, because integer default value is null"*

✅ The idea is right. Small correction: it's **not always a NullPointerException**. In JDBC code (`statement.setInt(1, employee.getId())`) you do get an NPE from unboxing null. With Hibernate and no `@GeneratedValue`, you get an `IdentifierGenerationException` instead. The real lesson: **`null` makes the mistake visible immediately, while `0` hides it.** And with `@GeneratedValue`, `null` is not an error at all. It's the signal to generate an id.

## ✅ Quick Recap
- `@GeneratedValue` = don't send ids, let them be generated.
- IDENTITY → MySQL `AUTO_INCREMENT`. AUTO → Hibernate picks (sequence table on MySQL in Boot 3).
- Boot 3: one `*_seq` table per entity. Boot 2: one global `hibernate_sequence`.
- AUTO costs extra calls and breaks if rows are inserted manually.
- Use `Integer`/`Long` (wrapper) for ids, not `int`/`long`.

## 🧠 Check Yourself
1. You use `AUTO` and see a table `employees_seq`. What is it for?
<details><summary>Answer</summary>
It stores `next_val`, the next id Hibernate will hand out for `employees`. Hibernate reads and updates it before inserting.
</details>

2. Why can inserting a row manually in MySQL cause problems with `AUTO` but not with `IDENTITY`?
<details><summary>Answer</summary>
With AUTO, Hibernate's sequence table doesn't know about the manual row, so it can later hand out the same id → duplicate key. With IDENTITY, MySQL itself tracks the auto-increment counter.
</details>

3. Why is `Integer id` preferred over `int id`?
<details><summary>Answer</summary>
`Integer` can be `null`, which clearly means "no id yet". Hibernate uses this to detect new entities, and a missing id fails fast. `int` defaults to `0`, which hides mistakes until a duplicate key error appears.
</details>
