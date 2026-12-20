# Transactions & `@Transactional` — All or Nothing

> **Class:** L26 · **Section:** 07-rest-apis-and-transactions · [⬅ Prev](02-safe-and-unsafe-http-methods.md) · [🏠 Index](../README.md) · [Next ➡](../08-custom-queries/01-jpql.md)

## 📖 Definition
> A **transaction** is a group of database statements treated as **one unit of work**: either **all** succeed and are saved (**commit**), or if any fails, **none** take effect (**rollback**). In Spring, **`@Transactional`** on a method wraps everything inside it in one transaction.

| Term | Definition |
|---|---|
| **Commit** | Make all changes in the transaction permanent. |
| **Rollback** | Undo every change made since the transaction began. |
| **`@Transactional`** | Spring annotation: "start a transaction before this method, commit after it, roll back on error." |
| **Atomicity** (A) | All or nothing. |
| **Consistency** (C) | Data moves from one valid state to another; rules and constraints hold. |
| **Isolation** (I) | Concurrent transactions don't see each other's half-done work. |
| **Durability** (D) | Once committed, data survives crashes. |
| **Isolation level** | How strictly transactions are separated (READ_COMMITTED, REPEATABLE_READ...). *Covered in a later class.* |

## 🧒 Explain Like I'm New

**Bank transfer:** move ₹1000 from A to B.
1. Subtract 1000 from A ✅
2. Add 1000 to B ❌ (server crashes)

Without a transaction, ₹1000 just **disappears**. With a transaction, the failure in step 2 **undoes step 1**, as if nothing happened.

`@Transactional` is like telling the database: *"Write everything in pencil. If I reach the end without problems, go over it in ink (commit). If anything goes wrong, erase it all (rollback)."*

## 🗺️ Diagram

**The s1, s2, s3 example from your notes:**
```mermaid
sequenceDiagram
    participant S as Transactional method
    participant DB as MySQL
    S->>DB: BEGIN
    S->>DB: s1 - insert a (5)
    DB-->>S: ok (not yet permanent)
    S->>DB: s2 - insert b (10)
    DB-->>S: ERROR
    S->>DB: ROLLBACK
    Note over DB: insert a is undone too.<br/>Table looks untouched.
```

**What Spring does around your method:**
```mermaid
flowchart LR
    A["Controller calls<br/>service.method()"] --> P["Spring proxy:<br/>BEGIN transaction"]
    P --> M["your method body<br/>save, save, save"]
    M -->|"no exception"| C["COMMIT"]
    M -->|"RuntimeException"| R["ROLLBACK"]
```

## 💻 Example

**Your notes' pseudo-code made real:**
```java
@Transactional
public void demo() {
    int a = 2 + 3;
    repo.save(new Employee(a));   // s1 - executed, but not committed yet
    int b = a + 5;
    repo.save(new Employee(b));   // s2 - suppose this throws
    // -> Spring rolls back s1 as well
}
```

**Realistic example: create an employee and a book together.**
```java
@Service
public class OnboardingService {

    @Autowired EmployeeRepository employeeRepository;
    @Autowired BookRepository bookRepository;

    @Transactional
    public void onboard(Employee employee, Book welcomeBook) {
        employeeRepository.save(employee);          // INSERT into employees
        if (welcomeBook.getName() == null) {
            throw new IllegalArgumentException("Book name required");  // RuntimeException
        }
        bookRepository.save(welcomeBook);           // INSERT into book
    }
}
```
If the book is invalid, the employee insert is **rolled back** too, so you never end up with half-onboarded data.

**What's inside `SimpleJpaRepository` (simplified):**
```java
@Repository
@Transactional(readOnly = true)          // default for every method: read-only transaction
public class SimpleJpaRepository<T, ID> ... {

    public Optional<T> findById(ID id) { ... }   // runs in a read-only transaction

    @Transactional                            // overrides: read-write transaction
    public <S extends T> S save(S entity) { ... }

    @Transactional
    public void deleteById(ID id) { ... }
}
```
So even without your own `@Transactional`, every single `save()` is already atomic. You only add `@Transactional` yourself when **several** calls must succeed or fail **together**.

## ⚠️ Common Mistakes & Gotchas

- **Checked exceptions don't roll back by default!** Spring rolls back on `RuntimeException` and `Error`, but a checked exception (e.g. `SQLException`, `IOException`) **commits** what was done so far. Fix it with:
  ```java
  @Transactional(rollbackFor = Exception.class)
  ```
- **Self-invocation bypasses the transaction.** If `methodA()` in the same class calls `this.methodB()` (which has `@Transactional`), no transaction starts. `@Transactional` works through the Spring **proxy**, and `this.` skips the proxy. Put the annotation on the method that's called from outside, or move it to another bean.
- **Catching the exception inside the method.** If you `try { ... } catch (Exception e) { log }`, Spring never sees the error and **commits**.
- **`@Transactional` on a `private` method** is ignored, again because of the proxy.
- **DDL statements (`CREATE`, `ALTER`) in MySQL auto-commit**, so they can't be rolled back.

## 📝 From Your Notes (clarified)

From the L26 class notes:
> *"Relational dbs exhibit transactional behaviour in all the queries where the data is getting changed. Transactional behaviour means either all the statements execute or none of the statements execute."* ✅ Correct, and that's the **A (Atomicity)** in ACID.

> *"when s3 fails, s1 and s2 are rolled back"* ✅ Correct, **provided the exception is unchecked** (or you set `rollbackFor`).

From the L26 summary: *"only unsafe operations like delete and save are marked as transactional, while read operations like get and find are non-transactional."*
🔧 **Gentle correction:** reads are **not** non-transactional. `SimpleJpaRepository` has `@Transactional(readOnly = true)` at the **class level**, so `findById`, `findAll` and the other reads run in a **read-only transaction**. `save` and `delete` override it with a normal (read-write) `@Transactional`. Read-only mode lets Hibernate skip dirty-checking, which makes reads a bit faster.

## ✅ Quick Recap

- Transaction = all-or-nothing unit of work (commit or rollback).
- ACID: Atomic, Consistent, Isolated, Durable.
- `@Transactional` on a service method groups many repository calls into one transaction.
- Default rollback only on **unchecked** exceptions. Use `rollbackFor` for checked ones.
- Repository reads run in **read-only** transactions, and save/delete in read-write ones.
- Isolation levels come later.

## 🧠 Check Yourself

1. A `@Transactional` method saves an employee and then throws `new SQLException("x")`. Is the employee saved?
<details><summary>Answer</summary>

**Yes**, by default. `SQLException` is a *checked* exception, and Spring only rolls back on unchecked ones unless you set `@Transactional(rollbackFor = Exception.class)`.
</details>

2. Why does calling `this.saveBoth()` from another method in the same service not start a transaction?
<details><summary>Answer</summary>

`@Transactional` is applied by a Spring proxy that wraps the bean. A call through `this` goes directly to the object and skips the proxy, so no transaction logic runs.
</details>

3. Do you need `@Transactional` around a single `employeeRepository.save(e)` call?
<details><summary>Answer</summary>

No. `SimpleJpaRepository.save` is already `@Transactional`. You need your own annotation only when several operations must succeed or fail together.
</details>
