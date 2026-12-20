# Repository Hierarchy & SimpleJpaRepository — Where the Code Really Lives

> **Class:** L25 · **Section:** 06-spring-data-repositories · [⬅ Prev](01-jpa-repository.md) · [🏠 Index](../README.md) · [Next ➡](03-crud-operations.md)

## 📖 Definition
> Spring Data repositories form an **inheritance chain of interfaces**. Generic, database-neutral interfaces (`Repository`, `CrudRepository`, ...) live in **spring-data-commons**. Database-specific ones (`JpaRepository`, `MongoRepository`, `CassandraRepository`) extend them. The actual code behind the JPA interfaces is the class **`SimpleJpaRepository`**.

| Term | Definition |
|---|---|
| **`Repository<T, ID>`** | Empty "marker" interface. Extending it tells Spring Data "please build a repository for me". |
| **`CrudRepository`** | Basic Create/Read/Update/Delete methods (`save`, `findById`, `deleteById`, `count` ...). |
| **`ListCrudRepository`** | Same as `CrudRepository`, but returns `List` instead of `Iterable`. |
| **`PagingAndSortingRepository` / `ListPagingAndSortingRepository`** | Adds `findAll(Sort)` and `findAll(Pageable)`. |
| **`QueryByExampleExecutor`** | Lets you search by giving an example object. |
| **`JpaRepository`** | JPA-specific extras (`flush`, `saveAndFlush`, `deleteAllInBatch`, `getReferenceById` ...). |
| **`SimpleJpaRepository`** | The real class implementing all of the above using JPA's `EntityManager`. It is annotated with `@Repository` and `@Transactional(readOnly = true)`. |
| **`@NoRepositoryBean`** | Put on an interface to tell Spring Data "don't create a bean for this one". It's for intermediate/generic interfaces. |

## 🧒 Explain Like I'm New

Picture a **family tree of job titles**:

- **Repository** = "Employee" (just a title, no duties listed)
- **CrudRepository** = "Clerk" (can file, find and shred documents)
- **ListCrudRepository** = "Clerk who hands you a neat list"
- **JpaRepository** = "Clerk who specialises in SQL filing cabinets"
- **MongoRepository** = "Clerk who specialises in MongoDB boxes"

Every clerk knows the **common duties** because they inherit them from the top. That's why `save()` and `findAll()` look the same whether you use MySQL, MongoDB or Cassandra.

Your `EmployeeRepository` is the newest clerk. It inherits **everything** above it. The person who actually does the work is `SimpleJpaRepository`. Spring quietly puts a "receptionist" (a **proxy**) in front of it, and that receptionist is what you get when you `@Autowired EmployeeRepository`.

## 🗺️ Diagram

**The family tree (from class notes):**

```mermaid
classDiagram
    class Repository~T, ID~
    class CrudRepository~T, ID~
    class ListCrudRepository~T, ID~
    class PagingAndSortingRepository~T, ID~
    class ListPagingAndSortingRepository~T, ID~
    class QueryByExampleExecutor~T~
    class JpaRepository~T, ID~
    class MongoRepository~T, ID~
    class EmployeeRepository
    class SimpleJpaRepository~T, ID~

    Repository <|-- CrudRepository
    CrudRepository <|-- ListCrudRepository
    Repository <|-- PagingAndSortingRepository
    PagingAndSortingRepository <|-- ListPagingAndSortingRepository
    ListCrudRepository <|-- JpaRepository
    ListPagingAndSortingRepository <|-- JpaRepository
    QueryByExampleExecutor <|-- JpaRepository
    ListCrudRepository <|-- MongoRepository
    JpaRepository <|-- EmployeeRepository
    JpaRepository <|.. SimpleJpaRepository : implements
```

| Interface | Jar |
|---|---|
| `Repository`, `CrudRepository`, `ListCrudRepository`, `PagingAndSorting...`, `QueryByExampleExecutor` | **spring-data-commons** (shared by every database) |
| `JpaRepository`, `SimpleJpaRepository` | **spring-data-jpa** |
| `MongoRepository` | spring-data-mongodb |
| `CassandraRepository` | spring-data-cassandra |

**What happens at startup:**

```mermaid
sequenceDiagram
    participant Boot as Spring Boot
    participant SD as Spring Data scanner
    participant Ctx as Spring container
    participant Svc as EmployeeService
    Boot->>SD: start, scan packages
    SD->>SD: found EmployeeRepository extends Repository
    SD->>SD: create SimpleJpaRepository for Employee
    SD->>Ctx: register proxy wrapping it as bean "employeeRepository"
    Ctx->>Svc: inject proxy into @Autowired field
    Svc->>Ctx: employeeRepository.save(emp)
    Note over Ctx: proxy forwards to SimpleJpaRepository.save()
```

## 💻 Example

```java
// spring-data-jpa (simplified from the library source)
@NoRepositoryBean                        // "don't make a bean for me - I'm generic"
public interface JpaRepository<T, ID> extends ListCrudRepository<T, ID>,
        ListPagingAndSortingRepository<T, ID>, QueryByExampleExecutor<T> { ... }

@Repository
@Transactional(readOnly = true)
public class SimpleJpaRepository<T, ID> implements JpaRepositoryImplementation<T, ID> {
    private final EntityManager entityManager;   // Hibernate does the real SQL
    // save(), findById(), findAll(), deleteById() ... all implemented here
}
```

```java
// Your code - no @Repository needed
public interface EmployeeRepository extends JpaRepository<Employee, Integer> { }
```

If you print the injected object in the service, it looks like a proxy, not your interface:
```java
logger.info("repo class = {}", employeeRepository.getClass());
// repo class = class jdk.proxy2.$Proxy112   <- a proxy; its target is a SimpleJpaRepository
```

**Contrast: `MyJPARepository` from L25**
```java
public interface MyJPARepository {   // does NOT extend Spring Data's Repository
    void test();
}
```
Spring Data ignores this interface because it has no `Repository` parent, so nothing builds an implementation for it. Spring can't create an object from a bare interface. You need a class that implements it **and** has `@Repository`/`@Component`, and if there are two such classes you need `@Primary` or `@Qualifier`. See [Primary & Qualifier](../01-spring-basics/03-primary-and-qualifier.md).

## ⚠️ Common Mistakes & Gotchas

- **Thinking the bean's type is literally `SimpleJpaRepository`.** It's a proxy that *implements your interface* and delegates to a `SimpleJpaRepository`. That's why you autowire by the interface type.
- **Putting `@NoRepositoryBean` on your real repository.** Then no bean is created, and autowiring fails with `No qualifying bean of type EmployeeRepository`.
- **Repository outside the scanned package.** Spring Data only scans the package of your `@SpringBootApplication` class and its sub-packages.
- **Adding `@Repository` on the interface "to make it work".** It's harmless but does nothing extra. The bean already exists because the interface extends `JpaRepository`.

## 📝 From Your Notes (clarified)

> *"JPARepository will have the implementation of SimpleJpaRepository and this will have @Repository annotation above it."*

✅ Correct: `SimpleJpaRepository` is the implementation and it carries `@Repository` (plus `@Transactional(readOnly = true)`).

> *"The employeeRepository that we are getting as autowired is actually having SimpleJPARepository as a data type."*

🔧 **Small correction:** the object you receive is a **proxy** (in the debugger, something like `jdk.proxy2.$Proxy112`). Its *target* is a `SimpleJpaRepository`. So the call flow is *proxy → SimpleJpaRepository*. The proxy is what lets Spring add transactions and exception translation around each call.

> *"We can see 'NoRepositoryBean' above JpaRepository and others, why? The implementing class of these already having repository annotation on top of it."*

🔧 **Gentle correction on the reason:** `@NoRepositoryBean` means *"don't create a repository bean for this interface"*. Interfaces like `JpaRepository<T, ID>` are generic templates that don't know which entity they're for. If Spring tried to make a bean for `JpaRepository` itself, it wouldn't know the table. So only **your** concrete interfaces (`EmployeeRepository`, `BookRepository`) get beans. It isn't related to `SimpleJpaRepository` having `@Repository`.

> *"We can write @Repository in EmployeeRepository or we can omit."* ✅ Correct.

## ✅ Quick Recap

- Chain: `EmployeeRepository → JpaRepository → ListCrudRepository → CrudRepository → Repository` (plus paging/sorting and query-by-example).
- Common parents live in **spring-data-commons**, which is why Mongo/Cassandra repos share `save`, `findAll` and the rest.
- The real code is in **`SimpleJpaRepository`**, and you receive a **proxy** around it.
- Any interface extending `Repository` gets a bean automatically, so you don't need `@Repository`.
- `@NoRepositoryBean` marks generic parent interfaces so Spring doesn't create beans for them.

## 🧠 Check Yourself

1. Why do `findAll()` and `save()` exist on both `JpaRepository` and `MongoRepository`?
<details><summary>Answer</summary>

Both extend `ListCrudRepository`/`CrudRepository` from **spring-data-commons**, which declare those methods. Each module (JPA, Mongo) supplies its own implementation.
</details>

2. `MyJPARepository` (no parent) can't be autowired, but `EmployeeRepository` (no annotation) can. Why?
<details><summary>Answer</summary>

`EmployeeRepository` extends Spring Data's `Repository` (via `JpaRepository`), so Spring Data generates an implementation and bean for it. `MyJPARepository` extends nothing from Spring Data, so nobody generates an implementation, and Spring can't instantiate an interface.
</details>

3. What would go wrong if `JpaRepository` didn't have `@NoRepositoryBean`?
<details><summary>Answer</summary>

Spring Data would try to create a repository bean for the generic `JpaRepository<T, ID>` itself. It doesn't know which entity `T` is, so startup would fail.
</details>
