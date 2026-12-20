# Storing Enums with @Enumerated (ORDINAL vs STRING)

> **Class:** L24 · **Section:** 05-entity-mapping · [⬅ Prev](02-primary-key-generation.md) · [🏠 Index](../README.md) · [Next ➡](04-timestamps.md)

## 📖 Definition
> **`@Enumerated`** tells JPA **how to store a Java `enum` field** in a database column: as its **position number** (`EnumType.ORDINAL`) or as its **name** (`EnumType.STRING`).

| Term | Definition |
|---|---|
| **enum** | A Java type with a fixed set of constants, e.g. `Department { HR, ACCOUNTS, TECH, ... }` |
| **Ordinal** | The constant's **position** in the enum, starting at 0 (`HR`=0, `ACCOUNTS`=1...) |
| **`EnumType.ORDINAL`** | Stores the position number. **This is the default if you write no annotation** |
| **`EnumType.STRING`** | Stores the constant's name, e.g. `"TECH"` |

## 🧒 Explain Like I'm New
Imagine a class where students are recorded by **seat number** instead of **name**.
- Seat 0 = Asha, Seat 1 = Bala, Seat 2 = Chitra.
- Your register says "Seat 1 scored 95".
- Tomorrow a new student, Deepa, sits in **seat 1**, and everyone shifts right.
- Now "Seat 1 scored 95" means **Deepa**, not Bala! 😱

That's **ORDINAL**: storing the *position*. If the order changes, old data silently means something else.

**STRING** is writing the **name** in the register: "Bala scored 95". New students don't change that.

## 🗺️ Diagram
```mermaid
flowchart LR
    E["Java: Department.TECH"] --> Q{"@Enumerated type?"}
    Q -- "ORDINAL (default)" --> O["DB stores: 2"]
    Q -- STRING --> S["DB stores: 'TECH'"]
    O --> R1["Breaks if enum order changes"]
    S --> R2["Safe when adding / reordering"]
```

## 💻 Example
```java
public enum Department     { HR, ACCOUNTS, TECH, PRODUCT, OPERATIONS, SALES }
public enum EmploymentType { FULL_TIME, INTERN, CONTRACT }

@Entity @Table(name = "employees")
public class Employee {

    @Enumerated(EnumType.STRING)      // stores "TECH"
    private Department department;

    @Enumerated(EnumType.ORDINAL)     // stores 0 / 1 / 2  (same as no annotation)
    private EmploymentType employmentType;
}
```
Saving `department = TECH, employmentType = INTERN`:
```sql
insert into employees (department, employment_type, ...) values ('TECH', 1, ...)
```
| id | department | employment_type |
|---|---|---|
| 1 | TECH | 1 |

### 💥 The ORDINAL danger, step by step
**Before:** `enum EmploymentType { FULL_TIME, INTERN, CONTRACT }`

| Constant | Ordinal |
|---|---|
| FULL_TIME | 0 |
| INTERN | 1 |
| CONTRACT | 2 |

Row saved: Asha is an **INTERN** → DB stores **1**.

**After** a developer adds `PART_TIME` in the middle:
`enum EmploymentType { FULL_TIME, PART_TIME, INTERN, CONTRACT }`

| Constant | Ordinal |
|---|---|
| FULL_TIME | 0 |
| **PART_TIME** | **1** |
| INTERN | 2 (was 1!) |
| CONTRACT | 3 (was 2!) |

Asha's row still says **1** → now read as **PART_TIME**. ❌ No error, just **wrong data**. With `STRING`, the row says `'INTERN'` and stays correct.

### Which to choose?
| | ORDINAL | STRING |
|---|---|---|
| Storage size | Tiny (number) | Bigger (text) |
| Readable in DB | ❌ `1`? What's 1? | ✅ `INTERN` |
| Safe to add / reorder constants | ❌ No | ✅ Yes |
| Safe to **rename** a constant | ✅ Yes | ❌ No (old rows hold the old name) |
| **Recommendation** | Avoid | ✅ **Use this** |

## ⚠️ Common Mistakes & Gotchas
- **Forgetting `@Enumerated`** → you get ORDINAL by default without realising it.
- **Renaming a constant with STRING** (e.g. `TECH` → `ENGINEERING`): old rows still contain `'TECH'` → error when loading (`No enum constant ... TECH`). Migrate the data first.
- **JDBC days (L21–L23)**: you did this by hand with `department.name()` to save and `Department.valueOf(rs.getString(...))` to read. `@Enumerated(STRING)` does exactly that for you.
- **Passing wrong text from the API**: `Department.valueOf("tech")` fails because it's case-sensitive.

## 📝 From Your Notes (clarified)
> *"@Enumerated(value = EnumType.ORDINAL)?" · "@Enumerated(value = EnumType.STRING)?"*

- **ORDINAL** stores the enum's **index** (0, 1, 2...). It's compact but fragile: adding or reordering constants silently corrupts the meaning of old rows.
- **STRING** stores the enum's **name** (`"TECH"`). It's readable and safe when you add new constants. **Prefer STRING.**

## ✅ Quick Recap
- `@Enumerated` decides how an enum is stored: number (ORDINAL) or name (STRING).
- ORDINAL is the **default**. Be explicit!
- ORDINAL breaks silently when constants are inserted or reordered.
- STRING is readable and safe. Just don't rename constants without migrating data.

## 🧠 Check Yourself
1. You have no `@Enumerated` on `department`. What gets stored for `TECH` (third constant)?
<details><summary>Answer</summary>
`2`. The default is ORDINAL, and positions start from 0.
</details>

2. Why is adding a constant in the middle dangerous with ORDINAL?
<details><summary>Answer</summary>
All constants after it shift to a new number, so existing rows now map to a different enum value. The data is silently wrong.
</details>

3. What's the one risk with STRING?
<details><summary>Answer</summary>
Renaming a constant. Old rows still have the old name, and loading them fails with "No enum constant".
</details>
