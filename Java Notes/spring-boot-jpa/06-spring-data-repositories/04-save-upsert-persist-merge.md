# `save()` = Upsert — persist vs merge

> **Class:** L26 · **Section:** 06-spring-data-repositories · [⬅ Prev](03-crud-operations.md) · [🏠 Index](../README.md) · [Next ➡](../07-rest-apis-and-transactions/01-put-vs-patch.md)

## 📖 Definition
> `save()` performs an **upsert**: *update if present, else insert*. It first asks "is this entity new?" If yes, it calls JPA's `persist` (INSERT). If no, it calls `merge` (UPDATE).

| Term | Definition |
|---|---|
| **Upsert** | **Up**date + In**sert**. Update the row if it exists, otherwise insert a new one. |
| **`isNew(entity)`** | Spring Data's check for "is this a brand-new entity?" By default it looks at the **id** field. |
| **`persist(entity)`** | JPA operation to make a *new* entity stored. Results in `INSERT`. |
| **`merge(entity)`** | JPA operation to copy an entity's state onto the stored row. Hibernate first `SELECT`s by id, then `UPDATE`s. |
| **EntityManager** | The JPA object (implemented by Hibernate) that actually performs `persist`, `merge`, `find` and `remove`. |

## 🧒 Explain Like I'm New

Imagine a **library register**. A person walks in with a book form.

- If the form has **no book number**, the librarian thinks "new book!", stamps a fresh number and adds a new line (**INSERT** / `persist`).
- If the form **has a book number**, the librarian looks up that line (**SELECT**) and overwrites it with the new details (**UPDATE** / `merge`).

The **id is the book number**. Hibernate uses it to decide which row you mean. With no id, Hibernate can't know which row to update, so it adds a new one.

## 🗺️ Diagram

```mermaid
flowchart TD
    A["employeeRepository.save(emp)"] --> B{"isNew(emp)?<br/>id == null"}
    B -->|"yes - no id"| C["entityManager.persist(emp)"]
    C --> D["INSERT new row<br/>id generated"]
    B -->|"no - id present"| E["entityManager.merge(emp)"]
    E --> F["SELECT row by id"]
    F --> G["UPDATE that row"]
```

## 💻 Example

**The real code inside `SimpleJpaRepository` (from your class notes):**
```java
@Transactional
public <S extends T> S save(S entity) {
    Assert.notNull(entity, "Entity must not be null");
    if (this.entityInformation.isNew(entity)) {   // new or old?
        this.entityManager.persist(entity);       // -> INSERT
        return entity;
    } else {
        return this.entityManager.merge(entity);  // -> SELECT + UPDATE
    }
}
```

**How `isNew` decides** (default behaviour, based on the `@Id` field):

| Id field type | Treated as **new** when... |
|---|---|
| Wrapper (`Integer`, `Long`) | id is **`null`** |
| Primitive (`int`, `long`) | id is **`0`** |

This is one more reason the class used `Integer id` instead of `int id`. `null` clearly means "not set yet", while `0` could be a real id.

**Path 1: insert (no id in request)**
```http
POST /employees
{ "name": "Asha", "age": 28, "department": "TECH" }
```
```sql
-- show-sql output (AUTO strategy uses a sequence table first)
select next_val as id_val from employees_seq for update
update employees_seq set next_val= ? where next_val=?
insert into employees (age, created_at, department, employee_name, ..., id) values (?, ?, ?, ?, ..., ?)
```

**Path 2: update (id present)**
```java
public Employee updateEmployee(Integer id, Employee employee) {
    employee.setId(id);                       // <-- crucial line
    return employeeRepository.save(employee); // id != null -> merge
}
```
```sql
select e1_0.id, e1_0.age, ... from employees e1_0 where e1_0.id=?
update employees set age=?, department=?, ..., updated_at=? where id=?
```

**Scenario: forget `employee.setId(id)` in the PUT method**
```http
PUT /employees/7
{ "name": "Asha", "age": 29 }
```
The id from the URL never reaches the entity, so `id == null`. `isNew` returns true, which leads to `persist` and an **INSERT**. You now have **two Ashas** (id 7 and a new id 8) instead of an updated one.

## ⚠️ Common Mistakes & Gotchas

- **Not setting the id before `save()` in an update API.** You get a duplicate row instead of an update.
- **Primitive `int id` with no `@GeneratedValue`.** Every new object has id `0`. The first save inserts row 0, and the next save tries to insert row 0 again, which gives a duplicate key error.
- **`merge` with an id that doesn't exist.** Older Hibernate inserted a new row. Newer Hibernate (6.6+, used by Spring Boot 3.4+) may throw an optimistic-locking error for entities with `@GeneratedValue`. Either way, check that the row exists first (`findById(...).orElseThrow(...)`).
- **Using the object you passed in after `merge`.** `merge` returns a *different*, managed copy. Use the **return value** of `save()`.
- **Expecting `save` to do a partial update.** `merge` copies **all** fields, including `null`s. See [PUT vs PATCH](../07-rest-apis-and-transactions/01-put-vs-patch.md).

## 📝 From Your Notes (clarified)

> *"If we use int, from the client side if we forget to pass id while creation/updation the default value will be 0, for 1st time it will execute, on 2nd time we will get duplicate key error."*

✅ Correct for an `int` id **without** `@GeneratedValue`: both saves try to INSERT id 0.

> *"If we use Integer, for the 1st time alone we will get null pointer exception, because integer default value is null."*

🔧 **Small refinement:** with JPA you usually won't see a plain `NullPointerException`.
- With `@GeneratedValue` and `id = null`, this is the *normal* case: `isNew` is true, and the database or Hibernate generates the id.
- **Without** `@GeneratedValue` and `id = null`, Hibernate throws `IdentifierGenerationException: ids for this class must be manually assigned before calling save()`.
- The NPE you remember comes from the **JDBC** version (L21–L23): `statement.setInt(1, employee.getId())` auto-unboxes a `null` `Integer`, which throws an NPE.

Either way, the lesson holds: **`Integer` fails loudly on the first missing id, while `int` silently uses 0 and fails later.**

From class notes: *"Hibernate needs an ID / Primary key to identify which row to update. If the primary key is not present, hibernate will not be able to identify which row to update and hence it saves the data in a new row."* ✅ Correct, and it's exactly the PUT scenario above.

## ✅ Quick Recap

- `save()` = upsert. `isNew` decides between `persist` (INSERT) and `merge` (SELECT + UPDATE).
- `isNew` checks the id: `null` (wrapper) or `0` (primitive) means new.
- For updates, **always set the id** on the entity before `save()`.
- Use the **returned** object from `save()`.
- `merge` overwrites every column, including fields you left `null`.

## 🧠 Check Yourself

1. `save(emp)` is called where `emp.getId()` is `12` and row 12 exists. Which SQL statements run?
<details><summary>Answer</summary>

`isNew` is false, so `merge` runs: first a `SELECT ... where id=12`, then an `UPDATE employees set ... where id=12`.
</details>

2. Why might a PUT API create a new row instead of updating?
<details><summary>Answer</summary>

Because the id from the URL was never set on the entity. With `id == null`, `isNew` is true, so `save()` calls `persist`, which runs an INSERT.
</details>

3. Book has `@Id @GeneratedValue private int id;`. How does `isNew` know a new Book is new?
<details><summary>Answer</summary>

For primitive ids, Spring Data treats `0` as new. A fresh `Book` has `id = 0` (the int default), so it's persisted and the generator assigns a real id.
</details>
