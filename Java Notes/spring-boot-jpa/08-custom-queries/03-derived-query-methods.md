# Derived Query Methods ("No Query")

> **Class:** L26 · **Section:** 08-custom-queries · [⬅ Prev](02-native-query.md) · [🏠 Index](../README.md) · [Next ➡](04-jpql-vs-native-vs-derived.md)

## 📖 Definition
> A **derived query method** is a repository method whose **name** is the query. Spring Data JPA reads the name (for example `findByAgeBetween`) and builds the JPQL/SQL for you. You write no `@Query` at all.

| Term | Definition |
|---|---|
| **Subject (prefix)** | What to do: `findBy`, `readBy`, `getBy`, `countBy`, `existsBy`, `deleteBy`. |
| **Property** | An entity **field name**, starting with a capital letter in the method name (`Age`, `Department`). |
| **Operator (keyword)** | How to compare: `GreaterThan`, `Between`, `Like` … (no keyword means "equals"). |
| **Connector** | `And` / `Or`, used to join several conditions. |
| **Query derivation** | Spring Data parses the method name at startup and turns it into a query. |

## 🧒 Explain Like I'm New
Think of ordering in a restaurant using the menu's own words. You don't explain the recipe. You just say *"Paneer butter masala with extra butter"*, and the kitchen knows what to make.

Derived methods work the same way. You *say* what you want in the method name, using words Spring understands:

`findByDepartmentAndSalaryGreaterThan(...)` → "find employees **by** department **and** salary **greater than** …"

Spring reads the name, writes the query, and runs it. It is as if you wrote no query at all.

## 🗺️ Diagram

Anatomy of a method name:

```mermaid
flowchart LR
    A["findBy"] --> B["Department"]
    B --> C["(equals)"]
    C --> D["And"]
    D --> E["Salary"]
    E --> F["GreaterThan"]
    A -.- A1["subject"]
    B -.- B1["property"]
    D -.- D1["connector"]
    F -.- F1["operator"]
```

How Spring turns it into SQL:

```mermaid
flowchart LR
    M["Method name<br/>findByAgeBetween(int, int)"] --> P["Spring Data parser<br/>(at startup)"]
    P --> J["JPQL<br/>where e.age between ?1 and ?2"]
    J --> H["Hibernate"]
    H --> S[("MySQL")]
```

## 💻 Example

**From class:**
```java
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    // department = ? AND salary > ?
    List<Employee> findByDepartmentAndSalaryGreaterThan(Department department, Long salary);

    // age BETWEEN ? AND ?
    List<Employee> findByAgeBetween(int start, int end);
}
```

SQL that Hibernate generates (simplified):
```sql
-- findByDepartmentAndSalaryGreaterThan(TECH, 50000)
select * from employees where department = 'TECH' and salary > 50000;

-- findByAgeBetween(25, 35)
select * from employees where age between 25 and 35;
```

Controller → service → repository (from class):
```java
@GetMapping("/employees-by-age")
public List<Employee> getEmployeesByAge(@RequestParam("start") Integer start,
                                        @RequestParam("end") Integer end) {
    return employeeService.findByAgeBetween(start, end);   // → employeeRepository.findByAgeBetween
}
```

**Keyword cheat sheet** (each `?` is filled in order from the method arguments):

| Keyword | Example method | Generated condition |
|---|---|---|
| *(none)* / `Is` / `Equals` | `findByName(String n)` | `name = ?` |
| `GreaterThan` | `findByAgeGreaterThan(int a)` | `age > ?` |
| `GreaterThanEqual` | `findByAgeGreaterThanEqual(int a)` | `age >= ?` |
| `LessThan` | `findBySalaryLessThan(Integer s)` | `salary < ?` |
| `Between` | `findByAgeBetween(int a, int b)` | `age between ? and ?` |
| `Like` | `findByNameLike(String p)` | `name like ?` (you pass `%`) |
| `Containing` | `findByNameContaining(String s)` | `name like %?%` |
| `StartingWith` | `findByNameStartingWith(String s)` | `name like ?%` |
| `In` | `findByDepartmentIn(List<Department> d)` | `department in (...)` |
| `IsNull` | `findByEmploymentTypeIsNull()` | `employment_type is null` |
| `OrderBy…Desc` | `findByDepartmentOrderBySalaryDesc(Department d)` | `... order by salary desc` |
| `Top` / `First` | `findTop3ByOrderBySalaryDesc()` | top 3 highest salaries |
| `countBy` | `countByDepartment(Department d)` | `select count(*) ...` |
| `existsBy` | `existsByName(String n)` | returns `boolean` |
| `deleteBy` | `deleteByAgeLessThan(int a)` | deletes matching rows (needs `@Transactional`) |

**AND vs OR precedence.** This name was mentioned in class:
```java
// select * from employees where age > 30 or (department = TECH and employmentType = INTERN)
List<Employee> findByAgeGreaterThanOrDepartmentAndEmploymentType(
        Integer age, Department department, EmploymentType type);
```
Just like in maths, where `×` is done before `+`, **`And` binds tighter than `Or`**. So Spring reads it as:
`age > ?` **OR** `(department = ? AND employmentType = ?)`, which matches the SQL comment from class. ✅

## ⚠️ Common Mistakes & Gotchas
- **The property name must match the field name exactly.** `findByEmpAge` fails at startup:
  ```
  No property 'empAge' found for type 'Employee'
  ```
  This is good: like JPQL, you find the bug when the app starts.
- **Use the Java field name, not the column name.** `findByCreatedAt` is right. `findByCreated_at` is wrong.
- **Argument order matters.** Arguments fill the conditions from left to right, in the order they appear in the name.
- **Match the argument types.** In class, `Employee.salary` is an `Integer`, but the method takes a `Long salary`. Depending on the Hibernate version, this can cause a type-mismatch error at runtime. Keep them the same (use `Integer` here, or change the field to `Long`).
- **Very long names hurt readability.** Something like `findByAgeGreaterThanOrDepartmentAndEmploymentTypeOrderBySalaryDesc` works, but it looks awkward in a code review. Once a name grows past 2–3 conditions, switch to `@Query` with JPQL.

## 📝 From Your Notes (clarified)
> *"No query?"*

💡 This is the third way to write a custom query, after JPQL and native SQL. You write **no query text at all**. You follow Spring Data's method-naming rules, and Spring builds the query from the method name. The full list of keywords is in the Spring Data JPA reference docs, under "Query Creation".

## ✅ Quick Recap
- The method **name is the query**: `findBy` + Property + Operator (+ `And`/`Or` …).
- No keyword means "equals". Common operators: `GreaterThan`, `Between`, `Like`, `In`, `OrderBy`.
- Property names must match entity **field names**, otherwise the app fails at startup.
- `And` binds tighter than `Or`.
- Great for simple filters. For long or complex conditions, use `@Query` instead.

## 🧠 Check Yourself
1. Write a derived method to find all INTERNs whose age is less than 25.
<details><summary>Answer</summary>

`List<Employee> findByEmploymentTypeAndAgeLessThan(EmploymentType type, Integer age);`
</details>

2. What does `findByAgeGreaterThanOrDepartmentAndEmploymentType` mean in SQL?
<details><summary>Answer</summary>
`age > ? OR (department = ? AND employment_type = ?)`, because AND is evaluated before OR.
</details>

3. You write `findBySalaryy(Integer s)`. When and how do you find out it's wrong?
<details><summary>Answer</summary>
At application startup. Spring Data fails to build the query with "No property 'salaryy' found for type 'Employee'".
</details>
