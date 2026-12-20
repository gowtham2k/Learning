# Entity Relationships: Intro (@OneToOne, @OneToMany, @ManyToOne, @ManyToMany)

> **Class:** L24 (intro only. Covered in depth in later classes) · **Section:** 05-entity-mapping · [⬅ Prev](04-timestamps.md) · [🏠 Index](../README.md) · [Next ➡](../06-spring-data-repositories/01-jpa-repository.md)

> 🚧 **This is an introduction.** In L24 the instructor only sketched this with a commented-out `Book` class. The goal here is to understand the *idea* and the vocabulary.

## 📖 Definition
> A **relationship** (association) links one entity to another, e.g. a `Book` borrowed by an `Employee`. In the database it is stored using a **foreign key**. In JPA you describe it with `@OneToOne`, `@OneToMany`, `@ManyToOne` or `@ManyToMany`.

| Term | Definition |
|---|---|
| **Foreign key (FK)** | A column in one table that holds the **primary key of a row in another table**, e.g. `book.employee_id → employees.id` |
| **`@JoinColumn`** | Says which column holds the foreign key (e.g. `@JoinColumn(name = "employee_id")`) |
| **`@OneToOne`** | One A ↔ exactly one B |
| **`@ManyToOne`** | Many A → one B (the most common one) |
| **`@OneToMany`** | One A → many B (the reverse side of ManyToOne) |
| **`@ManyToMany`** | Many A ↔ many B. Needs a **join table** in between |
| **Join table** | An extra table that only stores pairs of ids, e.g. `employee_book(employee_id, book_id)` |

## 🧒 Explain Like I'm New
Think of a **company library**:
- Each **book** card has a line "Currently with: Employee #7". That line is the **foreign key**. It doesn't copy the employee's whole details, it just *points* to them by id.
- How to read the annotation name: **"this class" To "the field's class"**. In `Book`, a field `@ManyToOne Employee employee` reads: "**Many** Books **To One** Employee".

## 🗺️ Diagram
**ManyToOne: many books, one employee (FK lives in `book`)**
```mermaid
erDiagram
    EMPLOYEES ||--o{ BOOK : "borrows"
    EMPLOYEES {
        int id PK
        string employee_name
    }
    BOOK {
        int id PK
        string name
        int employee_id FK
    }
```

**ManyToMany: needs a join table**
```mermaid
erDiagram
    EMPLOYEES ||--o{ EMPLOYEE_BOOK : "has"
    BOOK ||--o{ EMPLOYEE_BOOK : "has"
    EMPLOYEE_BOOK {
        int employee_id FK
        int book_id FK
    }
```

## 💻 Example
The commented code from class (L24), cleaned up:
```java
@Entity
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @ManyToOne                            // many books -> one employee
    @JoinColumn(name = "employee_id")     // FK column in the "book" table
    private Employee employee;
}
```
Generated SQL (roughly):
```sql
create table book (
    id integer not null auto_increment,
    name varchar(255),
    employee_id integer,
    primary key (id),
    foreign key (employee_id) references employees (id)
)
```
Data example:

**employees**
| id | employee_name |
|---|---|
| 1 | Asha |
| 2 | Bala |

**book**
| id | name | employee_id (FK) |
|---|---|---|
| 10 | Clean Code | 1 |
| 11 | Effective Java | 1 |
| 12 | Java Concurrency | 2 |

Asha (id 1) has two books → **many books to one employee**.

### The four types, with the class's sentences
| Annotation | Class meaning (from code comments) |
|---|---|
| `@OneToOne` | "one employee can borrow only one book at a time, and one book will be associated only with one employee at a time" |
| `@OneToMany` | "one book is associated with many employees". The field would then be a collection: `List<Employee>` |
| `@ManyToOne` | "many books can be associated with one employee" |
| `@ManyToMany` | "one book can be borrowed by multiple employees and one employee can borrow multiple books" |

## ⚠️ Common Mistakes & Gotchas
- **Confusing direction**: always read it as *this class* → *field type*. `@ManyToOne` on a single object field, `@OneToMany`/`@ManyToMany` on a **collection** field.
- **Foreign key ≠ sequence table.** The `*_seq` tables from `AUTO` are only for generating ids. They have nothing to do with relationships (a question that came up in L25).
- **Infinite JSON loops**: if `Employee` has `List<Book>` and `Book` has `Employee`, Jackson can loop forever when returning JSON. You'll learn fixes later (`@JsonIgnore`, DTOs).
- **Lazy loading surprises** and **cascade** settings: important topics for later classes.

## 📝 From Your Notes (clarified)
Your PDF doesn't cover relationships yet. That fits: L24 only introduced the names. Keep this page as a vocabulary reference for when the topic comes back.

## ✅ Quick Recap
- Relationships link entities. In the DB they're stored as **foreign keys**.
- `@JoinColumn` names the FK column.
- `@ManyToOne` (most common): FK sits on the "many" side.
- `@ManyToMany` needs a **join table**.
- Read annotation names as "this class To field's class".

## 🧠 Check Yourself
1. In `Book`, the field `Employee employee` is annotated with `@ManyToOne`. Which table gets the FK column?
<details><summary>Answer</summary>
The `book` table gets `employee_id`, which points to `employees.id`.
</details>

2. Why does `@ManyToMany` need a third table?
<details><summary>Answer</summary>
A single FK column can hold only one id. To store many-to-many pairs, you need a join table with rows like `(employee_id, book_id)`.
</details>

3. What is a foreign key, in one sentence?
<details><summary>Answer</summary>
A column whose value is the primary key of a row in another table, linking the two rows.
</details>
