# What is ORM (Object Relational Mapping)?

> **Class:** L23 · **Section:** 04-orm-jpa-hibernate · [⬅ Prev](../03-jdbc-basics/05-auto-increment.md) · [🏠 Index](../README.md) · [Next ➡](02-jpa-vs-hibernate.md)

## 📖 Definition
> **ORM (Object Relational Mapping)** is a technique, and a set of tools, that automatically converts Java **objects** into **rows** of a relational database table and back again. You work with classes and objects, and the ORM tool writes the SQL for you.

| Term | Definition |
|---|---|
| **Object** | An instance of a Java class in memory, e.g. `new Employee()` |
| **Relational database** | A database that stores data in **tables** (rows + columns) with a fixed schema and is queried with **SQL** |
| **Mapping** | The rule that says "this class ↔ that table, this field ↔ that column" |
| **ORM tool / framework** | A library that applies those rules for you, e.g. **Hibernate**, EclipseLink, OpenJPA |

## 🧒 Explain Like I'm New
Imagine you speak only **English** (Java) and the database speaks only **French** (SQL tables).

- With **JDBC** (what we did in L21–L23), *you* are the translator. For every field, you write `resultSet.getString("name")`, `statement.setInt(1, ...)`, and so on, word by word.
- With an **ORM**, you hire a professional translator (**Hibernate**). You hand over an `Employee` object, and it writes the `INSERT` for you. You ask for employee 5, and it gives you back an `Employee` object.

In L23 we saw why manual translation hurts:
- Add, remove or rename a column → you must update the mapping code by hand.
- Use the wrong column number (`getInt(3)` instead of `getInt(1)`) → data gets silently **swapped**. The app "works" but the data is wrong.
- 30 fields = 30 lines of `get`/`set` in every query method. That doesn't scale.

ORM fixes all of this by doing the mapping **once**, declared with annotations.

## 🗺️ Diagram

**How things map**
```mermaid
flowchart LR
    subgraph JAVA["Java world"]
        C["class Employee"]
        O["object: new Employee()"]
        F["field: private String name"]
    end
    subgraph DB["Relational DB world"]
        T["table: employees"]
        R["row: 1, 'Piyush', 25, TECH"]
        COL["column: name varchar(255)"]
    end
    C <--> T
    O <--> R
    F <--> COL
```

**Who writes the SQL?**
```mermaid
flowchart TD
    A["Your code"] -->|JDBC| B["You write SQL + map every column by hand"]
    A -->|ORM| D["Hibernate writes SQL + maps columns automatically"]
    B --> DBX[(MySQL)]
    D --> DBX
```

## 💻 Example

**Before: JDBC (L21–L23), manual mapping**
```java
public Employee getEmployee(Integer id) throws SQLException {
    String sql = "select * from employees where id = ?";
    PreparedStatement statement = getConnection().prepareStatement(sql);
    statement.setInt(1, id);
    ResultSet rs = statement.executeQuery();

    if (rs.next()) {
        Employee e = new Employee();
        e.setId(rs.getInt("id"));                     // map column -> field
        e.setName(rs.getString("name"));              // map column -> field
        e.setAge(rs.getInt("age"));                   // ...
        e.setDepartment(Department.valueOf(rs.getString("department")));
        // ...and so on for EVERY column
        return e;
    }
    return null;
}
```

**After: ORM with Spring Data JPA + Hibernate (L25–L26)**
```java
@Entity                       // "Hibernate, map this class to a table"
@Table(name = "employees")
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private Integer age;
    // ...
}

public interface EmployeeRepository extends JpaRepository<Employee, Integer> { }

// In the service: one line, no SQL, no ResultSet
Employee e = employeeRepository.findById(id).orElse(null);
```
Hibernate runs this SQL for you (you can see it with `spring.jpa.show-sql=true`):
```sql
select e1_0.id, e1_0.age, e1_0.name, ... from employees e1_0 where e1_0.id=?
```

### ORM tools you may hear about
| Tool | What it is |
|---|---|
| **Hibernate** | The most popular ORM. It is the default in Spring Boot |
| **EclipseLink** | Another full ORM. It is the reference JPA implementation |
| **OpenJPA** | Apache's ORM (the class tried it in the `pom.xml`) |
| **MyBatis (formerly iBATIS)** | A "SQL mapper", not a full ORM. You still write SQL, and it maps the results to objects |

### Relational vs NoSQL (from your class notes)
| Relational (SQL), ORM works ✅ | NoSQL, JPA/Hibernate do not apply ❌ |
|---|---|
| MySQL, PostgreSQL, Oracle, SQL Server, H2, IBM DB2, MariaDB, SQLite, CockroachDB | MongoDB, DynamoDB, Cassandra, HBase (columnar), Couchbase |

**Why only relational?** ORM assumes **tables with a fixed schema** and the **SQL** language. NoSQL stores data differently: documents like `{id: 1, name: ...}`, key-value pairs or wide columns, often with no fixed schema. For those, Spring has separate modules: **Spring Data MongoDB** and **Spring Data Cassandra**.

## ⚠️ Common Mistakes & Gotchas
- **"ORM means I never need SQL."** No. You still need SQL to understand what Hibernate generates, to debug slow queries, and to write native queries.
- **Thinking ORM is magic.** It only knows what you tell it through annotations (`@Entity`, `@Id`, `@Column`...).
- **Using JPA for MongoDB.** JPA is for relational DBs only. Use `MongoRepository` for MongoDB.

## 📝 From Your Notes (clarified)
> *"ORM ?- object related mapping"*

Small fix: it's **Object *Relational* Mapping**. "Relational" refers to relational databases (tables).

> *"Hibernate - ORM tool/ framework. Only works with sql databases and not with nosql, because they will have different schema and stores data in different format"*

✅ Correct. Hibernate ORM targets relational DBs.

## ✅ Quick Recap
- ORM = automatic conversion between Java objects and DB table rows.
- Class ↔ table, object ↔ row, field ↔ column.
- It removes repetitive, error-prone `ResultSet` mapping code.
- Hibernate is the default ORM in Spring Boot. EclipseLink and OpenJPA are alternatives.
- ORM/JPA is for **relational** DBs. NoSQL uses other Spring Data modules.

## 🧠 Check Yourself
1. Name two problems with manual JDBC mapping that ORM solves.
<details><summary>Answer</summary>
(1) Schema changes (add, rename or remove a column) force you to edit mapping code everywhere. (2) A wrong column index or name silently swaps data. Also: lots of repetitive code that doesn't scale to many fields.
</details>

2. Can you use Hibernate with MongoDB?
<details><summary>Answer</summary>
Not Hibernate ORM / JPA. MongoDB is a document (NoSQL) store with no fixed tables. Use Spring Data MongoDB (`MongoRepository`) instead.
</details>

3. In ORM, what does one *row* of the `employees` table correspond to in Java?
<details><summary>Answer</summary>
One `Employee` object.
</details>
