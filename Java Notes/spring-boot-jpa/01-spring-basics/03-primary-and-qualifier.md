# Interfaces with Many Implementations: @Primary & @Qualifier

> **Class:** L25 · **Section:** 01-spring-basics · [⬅ Prev](02-beans-and-stereotype-annotations.md) · [🏠 Index](../README.md) · [Next ➡](../02-lombok/01-lombok-annotations.md)

## 📖 Definition
> When you `@Autowired` an **interface**, Spring looks for beans of classes that **implement** it. If it finds exactly one, it injects it. If it finds several, you must tell Spring which one to use with **`@Primary`** or **`@Qualifier`**.

| Term | Definition |
|---|---|
| **Candidate bean** | Any bean whose type matches the field being autowired. |
| **Bean name** | The ID of a bean. By default it is the class name in camelCase (`mongoRepositoryImpl`). You can set it yourself with `@Repository("my-bean1")`. |
| **@Primary** | Goes on a **bean class**: "if there is a tie, choose me by default". |
| **@Qualifier("name")** | Goes at the **injection point**: "I want exactly the bean called *name*". |
| **NoUniqueBeanDefinitionException** | Error: Spring found more than one candidate and doesn't know which one to choose. |
| **NoSuchBeanDefinitionException** | Error: Spring found **zero** candidates. |

## 🧒 Explain Like I'm New
You call a taxi company and say: "Send me **a driver**" (the interface).

- If the company has **no drivers**, nobody comes → *NoSuchBean*.
- If it has **one driver**, that driver comes. ✅
- If it has **two drivers**, the dispatcher is confused → *NoUniqueBean*.
  - The company can mark one driver as the **default** → `@Primary`.
  - Or you can ask **by name**: "Send me Ravi" → `@Qualifier("ravi")`.
  - **Asking by name always wins** over the company's default.

Also: you can't hire a **job description**. An interface is only a contract, so Spring can't do `new MyJPARepository()`. It needs a real class.

## 🗺️ Diagram

```mermaid
flowchart TD
    A["@Autowired MyJPARepository repo"] --> Q{"@Qualifier present?"}
    Q -- yes --> QN{Bean with that name exists?}
    QN -- yes --> OK1[Inject that bean]
    QN -- no --> ERR1[NoSuchBeanDefinitionException]
    Q -- no --> N{How many implementing beans?}
    N -- "0" --> ERR1
    N -- "1" --> OK2[Inject the only one]
    N -- "2 or more" --> P{"Exactly one has @Primary?"}
    P -- yes --> OK3["Inject the @Primary bean"]
    P -- no --> ERR2[NoUniqueBeanDefinitionException]
```

## 💻 Example
The interface (a contract only, so no bean is created):
```java
//@Repository   <- adding this here does NOT help: an interface can't be instantiated
public interface MyJPARepository {
    void test();
}
```

**Step 1: one implementation → works**
```java
@Repository
public class MongoRepositoryImpl implements MyJPARepository {
    public void test() { System.out.println("Mongo test"); }
}
// @Autowired MyJPARepository repo;  -> gets MongoRepositoryImpl ✅
```

**Step 2: add a second implementation → error**
```java
@Repository
public class CassandraRepositoryImpl implements MyJPARepository {
    public void test() { System.out.println("Cassandra test"); }
}
// 💥 NoUniqueBeanDefinitionException: expected single matching bean but found 2
```

**Step 3: fix it (the class version)**
```java
@Repository(value = "my-bean1")   // custom bean name
@Primary                          // default choice
public class MongoRepositoryImpl implements MyJPARepository { ... }

@Repository(value = "my-bean2")
@Primary                          // two @Primary -> ambiguous again...
public class CassandraRepositoryImpl implements MyJPARepository { ... }

@RestController
public class EmployeeController {
    @Autowired
    @Qualifier(value = "my-bean2")   // ...but Qualifier wins, so no error ✅
    MyJPARepository myJPARepository; // -> CassandraRepositoryImpl
}
```

| Situation | Result |
|---|---|
| Interface only, no impl | ❌ NoSuchBeanDefinitionException |
| 1 impl with `@Repository` | ✅ injected |
| 2 impls, no hints | ❌ NoUniqueBeanDefinitionException |
| 2 impls, one `@Primary` | ✅ the primary one |
| 2 impls, both `@Primary`, no qualifier | ❌ "more than one 'primary' bean found" |
| Any of the above + `@Qualifier("my-bean2")` | ✅ `my-bean2` |

## ⚠️ Common Mistakes & Gotchas
- **Typo in the qualifier name:** `@Qualifier("my-bean3")` → NoSuchBeanDefinitionException.
- **Forgetting the default bean name** when you don't set one: it is the class name with a lowercase first letter (`cassandraRepositoryImpl`).
- **Putting `@Primary` on the interface:** it belongs on the implementing **class** (the bean).
- **Putting `@Qualifier` on the implementing class** to *choose* a bean: choosing happens at the **injection point** (the field or constructor parameter).

## 📝 From Your Notes (clarified)
> *"@Repository Interface MyJPARepository{} And auto wire this in service, we will get error, because spring won't know how to create obj of this, it needs implementing class"*

✅ Correct. An interface can't be instantiated.

> *"Now if we put @repository in any of the implementing class, it will work ... what if both having @repository? We will get error, we can use @Primary or @Qualifier"*

✅ Correct. One more rule from class to remember: **`@Qualifier` has higher priority than `@Primary`**. Even with two `@Primary` beans, a `@Qualifier` at the injection point resolves the conflict.

> ⏭️ Teaser: your `EmployeeRepository extends JpaRepository` is also only an interface, yet it works **without** any class you wrote. Why? See [Repository Hierarchy & SimpleJpaRepository](../06-spring-data-repositories/02-repository-hierarchy-and-simplejparepository.md).

## ✅ Quick Recap
- Spring needs a **class** to make a bean, not an interface.
- 1 implementation → automatic. 2+ → you must choose.
- `@Primary` (on the class) = the default choice.
- `@Qualifier("name")` (at the injection point) = an exact choice, and it **beats** `@Primary`.
- Set custom bean names with `@Repository("name")` / `@Component("name")` / `@Service("name")`.

## 🧠 Check Yourself
1. Both implementations have `@Primary` and the field has no `@Qualifier`. What happens?
<details><summary>Answer</summary>Startup fails: Spring finds more than one "primary" bean and still can't decide.</details>

2. Where do you write `@Primary`, and where do you write `@Qualifier`?
<details><summary>Answer</summary><code>@Primary</code> goes on the bean <b>class</b>. <code>@Qualifier</code> goes at the <b>injection point</b> (the field or constructor parameter being autowired).</details>

3. What is the default bean name of `CassandraRepositoryImpl`?
<details><summary>Answer</summary><code>cassandraRepositoryImpl</code> (the class name with the first letter in lowercase).</details>
