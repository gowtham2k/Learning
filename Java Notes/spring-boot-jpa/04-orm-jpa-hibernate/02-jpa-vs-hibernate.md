# JPA vs Hibernate (vs Spring Data JPA)

> **Class:** L23 / L24 · **Section:** 04-orm-jpa-hibernate · [⬅ Prev](01-what-is-orm.md) · [🏠 Index](../README.md) · [Next ➡](03-spring-boot-jpa-setup.md)

## 📖 Definition
> **JPA (Jakarta Persistence API)** is a **specification**: a contract of interfaces and annotations (package `jakarta.persistence.*`) that describes *how* Java objects should be saved to relational databases. **Hibernate** is an **implementation** of that contract: the real code that does the work.

| Term | Definition |
|---|---|
| **Specification / contract** | A set of rules, interfaces and annotations with **no working code** behind them |
| **JPA** | The Java standard for ORM: `@Entity`, `@Id`, `@Table`, `EntityManager`, JPQL... Formerly "Java Persistence API", now "Jakarta Persistence" |
| **Hibernate** | The most popular JPA implementation (it also has extra features of its own) |
| **Other implementations** | EclipseLink, OpenJPA |
| **Spring Data JPA** | A Spring layer **on top of** JPA that gives you ready-made repositories (`JpaRepository`) so you rarely touch `EntityManager` directly |

## 🧒 Explain Like I'm New
Think of a **cricket rulebook** and a **player**.
- The **rulebook (JPA)** says: "A batsman must be able to hit the ball." It cannot play by itself.
- The **player (Hibernate)** actually goes out and hits the ball.
- You can swap players (EclipseLink, OpenJPA) because they all follow the **same rulebook**.

You already know this pattern from Java:
- `java.sql.Connection` (JDBC) is just an **interface**.
- The **MySQL driver** (`mysql-connector-j`) contains the class that **implements** it.

JPA ↔ Hibernate is exactly the same idea, one level higher.

And **Spring Data JPA** is like a **team manager**. You say "save this employee", and the manager tells the player (Hibernate) what to do. You don't even talk to the player directly.

## 🗺️ Diagram

**The layers, top to bottom**
```mermaid
flowchart TD
    A["Your code: EmployeeService"] --> B["Spring Data JPA: EmployeeRepository / JpaRepository"]
    B --> C["JPA API: EntityManager, @Entity (contract)"]
    C --> D["Hibernate (implementation)"]
    D --> E["JDBC API"]
    E --> F["MySQL driver: mysql-connector-j"]
    F --> G[(MySQL)]
```

**One contract, many implementations**
```mermaid
flowchart LR
    JPA["JPA contract<br/>save, find, delete..."] --> H["Hibernate"]
    JPA --> EL["EclipseLink"]
    JPA --> OJ["OpenJPA"]
```

## 💻 Example

From your class notes (L23):
```text
java classes  --> jpa layer --> hibernate / openjpa / eclipselink

jpa {
    save()      --> save()   { ...... }   // Hibernate writes the body
    update()    --> update() { ...... }
    delete()
    get()
    getAll()
}
```
The left side is the **declaration** (JPA). The right side, with `{ ... }`, is the **implementation** (Hibernate).

**Which annotation comes from where?** Look at the imports in `Employee.java`:
```java
import jakarta.persistence.*;                       // JPA standard -> works with ANY implementation
import org.hibernate.annotations.CreationTimestamp; // Hibernate-only extra
import org.hibernate.annotations.UpdateTimestamp;   // Hibernate-only extra

@Entity                                   // JPA
@Table(name = "employees")                // JPA
public class Employee {
    @Id                                   // JPA
    @GeneratedValue(strategy = GenerationType.IDENTITY) // JPA
    private Integer id;

    @CreationTimestamp                    // Hibernate (not portable to EclipseLink)
    private Date createdAt;
}
```

**Class demo: remove the implementation and see it break.** In `pom.xml` the instructor excluded Hibernate from the starter:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```
Result: the app fails to start. Only the **contract** is left and there is no **player**. Adding another implementation (OpenJPA/EclipseLink) would be needed to fill the gap.

## ⚠️ Common Mistakes & Gotchas
- **"JPA and Hibernate are the same thing."** They are not. JPA = interface, Hibernate = implementation. Many people mix the words up in conversation, though.
- **Using Hibernate-only annotations and expecting portability.** `@CreationTimestamp` will not work if you switch to EclipseLink.
- **Old tutorials use `javax.persistence`.** Spring Boot 3 uses **`jakarta.persistence`**. The package was renamed when Java EE moved to Eclipse (Jakarta EE).

## 📝 From Your Notes (clarified)
> *"Jpa provides contract and hibernate is the framework which implements the contract"*

✅ Exactly right. One small addition: **Spring Data JPA** is a third layer *above* JPA. It gives you `JpaRepository`, so you don't call Hibernate or `EntityManager` yourself.

## ✅ Quick Recap
- JPA = **specification** (rules + interfaces + annotations), package `jakarta.persistence`.
- Hibernate = **implementation** (actual code). EclipseLink and OpenJPA are alternatives.
- Spring Data JPA = convenience layer that gives repositories on top of JPA.
- `org.hibernate.annotations.*` = Hibernate-only extras.
- Without an implementation on the classpath, JPA alone cannot run.

## 🧠 Check Yourself
1. Which one has the actual code that generates `INSERT` statements: JPA or Hibernate?
<details><summary>Answer</summary>
Hibernate. JPA only defines the contract (e.g. `EntityManager.persist()`). Hibernate implements it and generates the SQL.
</details>

2. Is `@Entity` a JPA or a Hibernate annotation? What about `@UpdateTimestamp`?
<details><summary>Answer</summary>
`@Entity` is JPA (`jakarta.persistence`). `@UpdateTimestamp` is Hibernate-specific (`org.hibernate.annotations`).
</details>

3. Give a Java analogy for the JPA ↔ Hibernate relationship.
<details><summary>Answer</summary>
JDBC `Connection` interface ↔ MySQL driver's implementing class. Or any `interface` ↔ `class implements interface`.
</details>
