# JPQL vs Native Query vs Derived Methods

> **Class:** L26 · **Section:** 08-custom-queries · [⬅ Prev](03-derived-query-methods.md) · [🏠 Index](../README.md) · [Next ➡](../README.md)

## 📖 Definition
> Spring Data JPA gives you **three ways** to write a custom query in a repository. They differ in *what language you write*, *when mistakes are caught*, and *how portable the query is*.

**JPQL** — an SQL-like query about Java entities and fields, written in `@Query("...")`. Hibernate translates it to SQL.
**Native query** — raw database SQL, written in `@Query(value = "...", nativeQuery = true)`. Sent to the DB as-is.
**Derived method** — no query text. Spring builds the query from the method name (`findByAgeBetween`).

## 🧒 Explain Like I'm New
Think of three ways to get coffee:

| Way | Coffee analogy | Query way |
|---|---|---|
| Pick from the menu by name | "One cappuccino, large" | **Derived method**: easiest, but only what's on the menu |
| Describe it to the barista | "Espresso, steamed milk, a bit of foam" | **JPQL**: flexible, and the barista (Hibernate) checks that it makes sense |
| Go behind the counter and make it yourself | You operate the machine | **Native SQL**: full control, but if you get it wrong, nobody stopped you |

## 🗺️ Diagram

**Which one should I use?**

```mermaid
flowchart TD
    S["I need a custom query"] --> Q1{"Simple filter?<br/>1-3 conditions on one entity"}
    Q1 -->|Yes| D["Derived method<br/>findByAgeBetween"]
    Q1 -->|No| Q2{"Needs DB-specific SQL,<br/>very complex SQL,<br/>or hand-tuned performance?"}
    Q2 -->|No| J["JPQL<br/>@Query select e from Employee e ..."]
    Q2 -->|Yes| N["Native query<br/>@Query nativeQuery = true"]
```

**When are mistakes caught?**

```mermaid
flowchart LR
    A["Derived method"] --> ST["App startup<br/>fails fast"]
    B["JPQL"] --> ST
    C["Native SQL"] --> RT["Runtime<br/>only when API is called"]
```

## 💻 Example

The **same** requirement, written all three ways: *"all employees in TECH with salary > 50000"*.

```java
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    // 1) Derived method — no query text
    List<Employee> findByDepartmentAndSalaryGreaterThan(Department department, Integer salary);

    // 2) JPQL — entity + field names, enum passed as a Java enum
    @Query("select e from Employee e where e.department = :dept and e.salary > :salary")
    List<Employee> techEmployeesJpql(@Param("dept") Department dept,
                                     @Param("salary") Integer salary);

    // 3) Native SQL — table + column names, enum passed as the stored text
    @Query(value = "select * from employees where department = ?1 and salary > ?2",
           nativeQuery = true)
    List<Employee> techEmployeesNative(String department, Integer salary);
}
```

Calling them:
```java
repo.findByDepartmentAndSalaryGreaterThan(Department.TECH, 50000);
repo.techEmployeesJpql(Department.TECH, 50000);
repo.techEmployeesNative("TECH", 50000);
```
All three end up running roughly the same SQL on MySQL:
```sql
select ... from employees where department = 'TECH' and salary > 50000
```

### Comparison table

| | Derived method | JPQL | Native query |
|---|---|---|---|
| **You write** | Only a method name | `@Query("...")` | `@Query(value="...", nativeQuery=true)` |
| **Refers to** | Entity fields | Entity class + fields (`Employee`, `createdAt`) | Table + columns (`employees`, `created_at`) |
| **Validated when** | Startup ✅ | Startup ✅ | Runtime ⚠️ |
| **DB portability** | Works on any SQL DB | Works on any SQL DB | Tied to one DB dialect |
| **Column rename safe?** | Yes (only `@Column` changes) | Yes | No, you must edit the SQL |
| **Performance** | Small translation cost | Small translation cost | No translation, and you can hand-tune it |
| **Readability** | Great when short, awful when long | Good | Good if you know SQL |
| **Best for** | Simple filters | Medium queries, joins between entities | Complex or DB-specific SQL, performance tuning |

### Pros & cons (from class notes)

**JPQL — Pros**
- Shows bugs in your query early, because the app won't start if a query is wrong.
- You don't worry when column names change, because you refer to Java objects and their fields.
- One standard format that works across databases.

**JPQL — Cons**
- Slightly higher latency, because Hibernate must convert JPQL into the database's SQL.

**How big is that cost really?** (example from class)
```
Query execution on DB server   : 2.000 s
Hibernate JPQL → SQL conversion: 0.030 s   (~30 ms)
-----------------------------------------
Total                          : 2.030 s   → conversion is ~1.5%, usually negligible
```
Hibernate also **caches** the translated query, so the conversion cost is mostly paid once, not on every call.

## ⚠️ Common Mistakes & Gotchas
- **Choosing native "for speed" by default.** The translation cost is tiny. You lose startup validation and portability for almost no gain. Use native only when you really need it.
- **Very long derived method names.** If a reviewer has to read a 70-character method name, use JPQL instead.
- **Mixing up names.** JPQL and derived methods use **Java** names. Native SQL uses **DB** names.
- **Enums.** JPQL and derived methods take the Java enum (`Department.TECH`). Native SQL takes what's stored in the column (`'TECH'` for STRING, a number for ORDINAL).

## 📝 From Your Notes (clarified)
> *"The advantage of writing jpql is if there's any error in the query the jpa doesn't allow to start the server, so a dev can see and fix the issues rather than getting errors in run time"*

✅ Correct, and the same applies to **derived methods**. Only **native** queries skip this check.

> *"nativeQuery = true -> we need to make this flag as true to write the native queries"* · *"No query?"*

✅ These are the other two approaches. Together with JPQL, they make up the three tools compared on this page.

## ✅ Quick Recap
- **Derived** = method name is the query. Simplest, checked at startup.
- **JPQL** = SQL-like but uses Java entities and fields. Checked at startup, portable.
- **Native** = real SQL. Most control, but errors show up only at runtime, and it is DB-specific.
- JPQL's translation cost is usually negligible (~30 ms vs seconds of DB time).
- Default to derived or JPQL, and use native only when you need it.

## 🧠 Check Yourself
1. Which two approaches catch query mistakes at application startup?
<details><summary>Answer</summary>
Derived query methods and JPQL. Native queries are only checked when they run.
</details>

2. The DBA renames column `salary` to `monthly_salary` and you update `@Column(name = "monthly_salary")`. Which of the three queries above still work without other changes?
<details><summary>Answer</summary>
The derived method and the JPQL query, because both refer to the Java field `salary`. The native query breaks, because it hard-codes the column name `salary`.
</details>

3. You need MySQL's full-text `MATCH ... AGAINST` search. Which approach do you use, and why?
<details><summary>Answer</summary>
A native query. It's a MySQL-specific feature that JPQL and derived methods can't express.
</details>
