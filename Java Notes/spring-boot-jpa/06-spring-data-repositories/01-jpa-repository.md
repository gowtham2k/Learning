# JpaRepository — Database Access Without Writing Code

> **Class:** L25 · **Section:** 06-spring-data-repositories · [⬅ Prev](../05-entity-mapping/05-relationships-intro.md) · [🏠 Index](../README.md) · [Next ➡](02-repository-hierarchy-and-simplejparepository.md)

## 📖 Definition
> **JpaRepository** is an interface from **Spring Data JPA**. When your own interface extends it, Spring creates the implementation for you at startup. You get ready-made methods to save, find, list, count and delete rows for one entity, and you never write the SQL or JDBC code yourself.

| Term | Definition |
|---|---|
| **Repository** | The layer (and the class/interface) whose only job is to talk to the database. Also called a *DAO* (Data Access Object). |
| **Spring Data JPA** | A Spring library (`spring-boot-starter-data-jpa`) that writes the repository implementation for you, using JPA/Hibernate underneath. |
| **`T` (first generic)** | The **entity class** that is mapped to a table, e.g. `Employee`. |
| **`ID` (second generic)** | The **Java type of that entity's primary key** (the field marked `@Id`), e.g. `Integer`. |
| **Proxy** | An object Spring generates at runtime. It "stands in" for your interface and forwards each call to the real implementation. |

## 🧒 Explain Like I'm New

Think of a **TV remote**. You press "Volume +", and you don't care what circuits are inside. The remote (the **interface**) lists the buttons. The TV company (Spring Data) built the electronics (the **implementation**).

In L21–L23 we built our own "remote and TV" by hand. `EmployeeRepository` was a class full of `Connection`, `PreparedStatement`, `ResultSet` and about 150 lines of mapping code.

In L25 we threw all of that away and wrote **one line**:

```java
public interface EmployeeRepository extends JpaRepository<Employee, Integer> { }
```

That's the whole repository. No class body and no SQL. Spring sees this interface when the app starts, builds an object that implements it, and registers it as a bean. Your service can then `@Autowired` it and call `save()`, `findById()`, `findAll()` and the other methods.

**How to read the generics:** `JpaRepository<Employee, Integer>` means "a repository for the `Employee` table, whose primary key is an `Integer`."

## 🗺️ Diagram

```mermaid
flowchart LR
    S["EmployeeService"] -->|"save(emp)"| R["EmployeeRepository<br/>(your interface)"]
    R --> P["Proxy object<br/>created by Spring"]
    P --> SJ["SimpleJpaRepository<br/>(real code)"]
    SJ --> EM["EntityManager<br/>(Hibernate)"]
    EM -->|"INSERT / SELECT ..."| DB[("MySQL")]
```

You only write the box on the left (the interface). Spring Data and Hibernate supply everything to its right.

## 💻 Example

**1. Entity** (already covered in section 05):
```java
@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;          // <-- primary key type is Integer
    private String name;
    // ...
}
```

**2. Repositories.** One per entity:
```java
// ID type = Integer, because Employee.id is Integer
public interface EmployeeRepository extends JpaRepository<Employee, Integer> { }

// Book.id is a primitive int, so we use its wrapper type Integer here (generics can't use primitives)
public interface BookRepository extends JpaRepository<Book, Integer> { }
```

**3. Using it in a service.** Spring injects the generated object:
```java
@Service
public class BookService {

    @Autowired
    BookRepository bookRepository;   // Spring gives us its auto-built implementation

    public void createBook(Book book) {
        bookRepository.save(book);   // we never wrote save() - it's inherited
    }
}
```

When `POST /books` is called with `{"name": "Clean Code"}`, the console (with `spring.jpa.show-sql=true`) shows something like:
```sql
insert into book (name, id) values (?, ?)
```

### Commonly used inherited methods

| Method | What it does | SQL it roughly runs |
|---|---|---|
| `save(entity)` | Insert if new, update if it exists | `INSERT ...` or `SELECT` + `UPDATE ...` |
| `saveAll(list)` | `save` for many | many inserts/updates |
| `findById(id)` | Fetch one, wrapped in `Optional` | `SELECT ... WHERE id = ?` |
| `findAll()` | Fetch all rows as a `List` | `SELECT ... FROM employees` |
| `findAllById(ids)` | Fetch several by id | `SELECT ... WHERE id IN (...)` |
| `existsById(id)` | `true`/`false` | `SELECT count(*) ... WHERE id = ?` |
| `count()` | Number of rows | `SELECT count(*) FROM employees` |
| `deleteById(id)` | Delete one row | `SELECT` then `DELETE ... WHERE id = ?` |
| `delete(entity)` / `deleteAll()` | Delete one / all | `DELETE ...` |
| `getReferenceById(id)` | Lazy reference (see [CRUD operations](03-crud-operations.md)) | nothing until you read a field |
| `findAll(Sort)` / `findAll(Pageable)` | Sorted / paged list | `... ORDER BY ...` / `... LIMIT ? OFFSET ?` |

## ⚠️ Common Mistakes & Gotchas

- **Wrong `ID` type.** If `Employee.id` is `Long` but you write `JpaRepository<Employee, Integer>`, you get startup or runtime type errors. The second generic **must match the `@Id` field's type**.
- **Using a primitive in generics.** `JpaRepository<Book, int>` doesn't compile, because Java generics only accept objects. Use `Integer` or `Long`.
- **Forgetting `@Entity` on the class.** You get `Not a managed type: class ...Employee` at startup.
- **Writing a class that implements `JpaRepository`.** Don't. You'd have to implement dozens of methods yourself. Just declare the interface.
- **One repository per entity.** `EmployeeRepository` can't save a `Book`, so `Book` needs its own `BookRepository`.

## 📝 From Your Notes (clarified)

> *"public interface EmployeeRepository extends JpaRepository<Employee, Integer> {} — Here in top of this we don't need to use @Repository, then if we autowire this in service it will work? How?"*

✅ Yes, it works without `@Repository`. Spring Data scans for interfaces that extend `Repository` (directly or indirectly) and creates a bean for each one. The full "how" is in the [next page](02-repository-hierarchy-and-simplejparepository.md).

> *"In interface JPArepository.class we have the methods (only definitions), but where are the implementations?"*

✅ They live in **`SimpleJpaRepository`**, a class inside the `spring-data-jpa` jar. Your calls go through a proxy into that class.

From class notes: **T** = the object mapped to a SQL table, **ID** = the data type of that table's primary key. ✅ Correct.

## ✅ Quick Recap

- `interface XRepository extends JpaRepository<Entity, IdType> {}` gives you a working repository.
- `T` = entity class, `ID` = type of its `@Id` field. They must match.
- Spring builds the implementation (a proxy → `SimpleJpaRepository`) at startup and registers it as a bean.
- You get `save`, `findById`, `findAll`, `deleteById`, `count` and more for free.
- Create one repository per entity (`EmployeeRepository`, `BookRepository`).

## 🧠 Check Yourself

1. Your entity has `@Id private Long employeeCode;`. How should the repository be declared?
<details><summary>Answer</summary>

`public interface EmployeeRepository extends JpaRepository<Employee, Long> {}`. The second generic must be the type of the `@Id` field, which is `Long`.
</details>

2. You never wrote a class for `EmployeeRepository`. What object is actually injected into `EmployeeService`?
<details><summary>Answer</summary>

A **proxy** object generated by Spring Data at startup. It forwards every method call to a `SimpleJpaRepository` instance, which uses Hibernate's `EntityManager` to run SQL.
</details>

3. Why can't `BookRepository` be used to save an `Employee`?
<details><summary>Answer</summary>

Because it was declared as `JpaRepository<Book, Integer>`, so its methods only accept and return `Book`. Each entity needs its own repository.
</details>
