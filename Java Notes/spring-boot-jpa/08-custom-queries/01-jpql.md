# JPQL — Java Persistence Query Language

> **Class:** L26 · **Section:** 08-custom-queries · [⬅ Prev](../07-rest-apis-and-transactions/03-transactional.md) · [🏠 Index](../README.md) · [Next ➡](02-native-query.md)

## 📖 Definition
> **JPQL (Java Persistence Query Language)** is a query language that comes with JPA. It looks like SQL, but you write it in terms of **Java entity classes and their fields**, not database tables and columns. Hibernate translates JPQL into the real SQL your database understands.

| Term | Definition |
|---|---|
| **`@Query`** | A Spring Data JPA annotation (`org.springframework.data.jpa.repository.Query`). You put it on a repository method to give that method your own query. |
| **Entity name** | The Java class name used in JPQL, for example `Employee`. The table name (`employees`) is not used. |
| **Alias** | A short name for the entity inside the query, for example `e` in `from Employee e`. |
| **Positional parameter** | A placeholder numbered by argument position: `?1`, `?2` … |
| **Named parameter** | A placeholder with a name, for example `:age`, linked to a method argument with `@Param("age")`. |
| **Startup validation** | When the app boots, Hibernate parses every JPQL query. A broken query stops the app from starting. |

## 🧒 Explain Like I'm New
Imagine you work at a library, and the books are stored in a back room you never see.

- **SQL** is like going into the back room and saying: *"Shelf `employees`, row where column `created_at` …"*. You need to know the exact shelf and column names.
- **JPQL** is like asking the librarian (Hibernate): *"Give me the **Employee** objects whose **age** is above 30."* You only talk about the Java things you already know. The librarian knows where they are kept in the back room.

So in JPQL:
- You write `Employee` (the class), **not** `employees` (the table).
- You write `createdAt` (the Java field), **not** `created_at` (the column).
- You write `select e`, **not** `select *`. JPQL returns **objects**, not loose columns, so `*` makes no sense. "Give me the whole `e` object" already means every field.

## 🗺️ Diagram

How a JPQL query becomes rows, and then objects:

```mermaid
flowchart LR
    A["JPQL in @Query<br/>select e from Employee e where e.age > :age"] --> B["Hibernate parser<br/>(checked at app startup)"]
    B --> C["MySQL SQL<br/>select ... from employees where age > ?"]
    C --> D[("MySQL DB")]
    D --> E["ResultSet rows"]
    E --> F["List of Employee objects"]
```

Request flow for `GET /employees/age?age=30`:

```mermaid
sequenceDiagram
    participant C as Client
    participant Ctrl as EmployeeController
    participant S as EmployeeService
    participant R as EmployeeRepository
    participant DB as MySQL
    C->>Ctrl: GET /employees/age?age=30
    Ctrl->>S: getEmployeesOlderThan(30)
    S->>R: getAllEmployeesOlderThanAge(30)
    R->>DB: select ... from employees where age > 30
    DB-->>R: rows
    R-->>S: List of Employee
    S-->>Ctrl: List of Employee
    Ctrl-->>C: JSON array
```

## 💻 Example

**Repository** — this is the corrected version of the class example:
```java
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    // Style 1: named parameter (recommended, easy to read)
    @Query("select e from Employee e where e.age > :age")
    List<Employee> getAllEmployeesOlderThanAge(@Param("age") int age);

    // Style 2: positional parameter (?1 = first method argument)
    @Query("select e from Employee e where e.age > ?1")
    List<Employee> getAllEmployeesOlderThanAge2(int age);
}
```

**Service** and **Controller** (from class):
```java
// EmployeeService
public List<Employee> getEmployeesOlderThan(int age) {
    return employeeRepository.getAllEmployeesOlderThanAge(age);
}

// EmployeeController
@GetMapping("/employees/age")
public List<Employee> getEmployeesOlderThan(@RequestParam("age") int age) {
    return employeeService.getEmployeesOlderThan(age);
}
```

**What Hibernate actually sends to MySQL** (you can see it because of `spring.jpa.show-sql=true`):
```sql
select e1_0.id, e1_0.age, e1_0.created_at, e1_0.department, e1_0.employment_type,
       e1_0.`employee-name`, e1_0.salary, e1_0.updated_at
from employees e1_0
where e1_0.age > ?
```
Notice that Hibernate turned `Employee` into `employees` (because of `@Table(name = "employees")`) and `createdAt` into `created_at`. You never had to write those names.

**What happens with a typo?** Suppose you write:
```java
@Query("select e from Employe e where e.agee > :age")   // two typos
```
The app **will not start**. You get an error like:
```
UnknownEntityException: Could not resolve root entity 'Employe'
  ... or ...
Could not resolve attribute 'agee' of 'com.example.jpa_hibernate.models.Employee'
```
(Older Hibernate versions call it `QuerySyntaxException`.) This is a **good thing**: you find the bug while starting the app on your laptop, not when a customer calls the API.

## ⚠️ Common Mistakes & Gotchas
- **Using table/column names in JPQL.** `select e from employees e where e.created_at > ...` fails. Use `Employee` and `createdAt`.
- **Writing `select *`.** It is not valid JPQL. Use `select e from Employee e`.
- **Named parameter without `@Param`.** `:age` with no `@Param("age")` works only because Spring Boot compiles your code with the `-parameters` flag, which keeps argument names. If that flag is missing, it fails. Adding `@Param` is safer.
- **Comparing different types.** For example, a `Date` field against an `int` argument (see below). JPQL checks types, so this may fail, or it may run and give results that make no sense.
- **Forgetting the alias.** `e.age` is clearer than `age`. Always prefix fields with the alias.

## 📝 From Your Notes (clarified)
> *"@Query - comes from jpa - jpql. here we will write jpql, we won't use \*, hibernate won't use it. - this understands java classes, obj rather than sql tables. So when writing jpql, make sure to address everything in terms of obj and their attributes"*

✅ Correct. One small detail: `@Query` belongs to **Spring Data JPA** (the Spring layer). The JPQL language inside it is the **JPA** standard.

> *"@Query("select e from Employee e where createdAt > :employeeAge")"*

⚠️ This was a classroom demo, so watch out: it compares `createdAt` (a **Date**) with `employeeAge` (an **int**), but the method is meant to find employees *older than an age*. The correct query is:
```java
@Query("select e from Employee e where e.age > :age")
```

> *"The advantage of writing jpql is if there's any error in the query the jpa doesn't allow to start the server, so a dev can see and fix the issues rather than getting errors in run time"*

✅ Exactly right. This "fail fast at startup" behaviour is JPQL's biggest advantage over native queries.

## ✅ Quick Recap
- JPQL = SQL-like queries about **Java entities and fields**, not tables and columns.
- Put it inside `@Query("...")` on a repository method.
- No `*`: use `select e from Employee e`.
- Parameters: `?1` (positional) or `:name` with `@Param("name")` (named).
- Hibernate checks every JPQL query **at startup**, so a broken query means the app won't boot.

## 🧠 Check Yourself
1. Why is `select * from Employee` invalid JPQL?
<details><summary>Answer</summary>
JPQL returns entity objects, not loose columns. You select the alias (`select e from Employee e`), and that already means the whole object with all its fields.
</details>

2. Your table column is `created_at`. What do you write in JPQL, and why?
<details><summary>Answer</summary>
`e.createdAt`, the Java field name. JPQL works on the entity. Hibernate maps the field to the column when it builds the SQL.
</details>

3. You misspell a field name in a JPQL `@Query`. When do you find out?
<details><summary>Answer</summary>
When the application starts. Hibernate parses JPQL during startup and refuses to boot, with an error such as "Could not resolve attribute".
</details>
