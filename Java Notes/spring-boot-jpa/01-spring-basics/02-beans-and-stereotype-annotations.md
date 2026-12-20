# Beans & Stereotype Annotations (@Component, @Service, @Repository)

> **Class:** L21 · **Section:** 01-spring-basics · [⬅ Prev](01-layered-architecture.md) · [🏠 Index](../README.md) · [Next ➡](03-primary-and-qualifier.md)

## 📖 Definition
> A **bean** is an object that the **Spring IoC container** creates, configures and manages for you. **Stereotype annotations** (`@Component`, `@Service`, `@Repository`, `@Controller`) mark a class so that Spring finds it at startup and makes a bean from it.

| Term | Definition |
|---|---|
| **Object** | Any instance created with `new` (or by reflection). It is just memory on the heap. |
| **Bean** | An object that Spring **successfully** created and registered in its container, ready for injection. |
| **IoC (Inversion of Control)** | You don't create the objects yourself. The framework creates them and gives them to you. |
| **IoC Container / ApplicationContext** | The "box" where Spring keeps all the beans. |
| **Component scanning** | At startup, Spring searches your packages for classes with stereotype annotations. |
| **@Component** | General annotation: "make a bean from this class". |
| **@Service** | A `@Component` for business-logic classes. It only improves readability. |
| **@Repository** | A `@Component` for data-access classes. It **also** turns database exceptions into Spring exceptions. |
| **@Controller / @RestController** | A `@Component` for web controllers. |
| **@Autowired** | "Spring, please inject a matching bean here." (Dependency Injection) |

## 🧒 Explain Like I'm New
Think of a **company HR department** (the Spring container).

- Without Spring: every manager hires their own staff with `new Employee()`. That gets messy.
- With Spring: HR hires everyone at startup and keeps a staff register. A manager just says "I need an EmployeeService" (`@Autowired`) and HR sends one over.

The annotations are like **job titles** on a CV. `@Service`, `@Repository` and `@Controller` are all "employees" (`@Component`). The title only tells everyone which **role** the class plays.

**Object vs bean:** a person who walks into the office is an *object*. They become a *staff member (bean)* only after joining succeeds. If they faint during the joining process (the constructor throws an exception), they never get into the register.

## 🗺️ Diagram

```mermaid
flowchart TD
    A[App starts] --> B[Component scan finds annotated classes]
    B --> C["Call constructor (object created in memory)"]
    C --> D{Constructor OK?}
    D -- yes --> E["Inject @Autowired dependencies"]
    E --> F[Bean registered in container]
    F --> G[Ready to be injected elsewhere]
    D -- "no (exception)" --> H[BeanCreationException]
    H --> I[Dependent beans fail too]
    I --> J[Application does NOT start]
```

```mermaid
classDiagram
    class Component
    class Service
    class Repository
    class Controller
    class RestController
    Component <|-- Service
    Component <|-- Repository
    Component <|-- Controller
    Controller <|-- RestController
```
*(Each one is "meta-annotated" with `@Component`, so Spring treats them all as components.)*

## 💻 Example
```java
@Repository            // could be @Component, but @Repository says "data access"
public class EmployeeRepository {
    EmployeeRepository() {
        logger.info("Inside employee repository, object - {}", this);
    }
}

@Service               // @Service == @Component with a clearer name
public class EmployeeService {
    @Autowired          // field injection (used in class)
    EmployeeRepository employeeRepository;
}
```

**Better: constructor injection** (recommended in real projects: fields can be `final`, testing is easy, and missing dependencies fail fast):
```java
@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) { // @Autowired optional
        this.employeeRepository = employeeRepository;
    }
}
```

**The "constructor throws" experiment from class:**
```java
@Component
public class DemoClass {
    int a;
    DemoClass() {
        System.out.println("inside a class " + this); // ✅ this DOES print
        a = 10 / 0;                                    // 💥 ArithmeticException
    }
}
```
What happens step by step:
1. Spring calls the constructor, so memory for the object **is** allocated and `this` exists. That's why the `println` works.
2. The division throws `ArithmeticException`, so the constructor never finishes.
3. Spring wraps it: **`BeanCreationException`** → caused by **`BeanInstantiationException`** → caused by **`ArithmeticException: / by zero`**.
4. Any bean that `@Autowired` this one fails with **`UnsatisfiedDependencyException`**.
5. The app **does not start**. The half-built object has no references left, so the garbage collector removes it later.

> 💡 **Read the stack trace bottom-up.** The last `Caused by:` line is the real root cause (`/ by zero`). The lines above it are only the wrappers.

## ⚠️ Common Mistakes & Gotchas
- **Forgetting the annotation:** with no `@Component`/`@Service`/... there is no bean, so `@Autowired` fails with "No qualifying bean of type ...".
- **Calling `new EmployeeService()` yourself:** that object is **not** a bean, so its `@Autowired` fields stay `null` → `NullPointerException`.
- **The class is outside the scanned package:** Spring scans only the package of the `@SpringBootApplication` class and its sub-packages.
- **Thinking "object created" means "bean created":** as the experiment shows, an object can exist briefly without ever becoming a bean.

## 📝 From Your Notes (clarified)
> *"@Component, [@Service, @Repository - these both are inherited from component and does not do any extra things"*

🟡 **Half right.**
- `@Service` → ✅ true. It adds nothing; it is just a clearer name than `@Component`.
- `@Repository` → ❌ it does **one extra thing**: **persistence exception translation**. Database-specific exceptions (like MySQL's `SQLIntegrityConstraintViolationException`) are converted to Spring's common `DataAccessException` family (e.g. `DataIntegrityViolationException`). Your service code then doesn't depend on which database you use.

> *"Object is created 2. Bean will be created ... what's that exception??"*

✅ Your order is right: object first, then bean. The exception is **`BeanCreationException`** (root cause `ArithmeticException`). Dependents get **`UnsatisfiedDependencyException`**.

## ✅ Quick Recap
- A **bean** is an object that Spring created successfully and manages.
- `@Service`, `@Repository` and `@Controller` are all `@Component`, with clearer names.
- `@Repository` also translates DB exceptions into Spring's `DataAccessException`.
- If a constructor throws, the object existed briefly but the **bean is never created** and the app fails to start.
- Read stack traces from the **bottom** (last `Caused by`).
- Prefer **constructor injection** over field `@Autowired`.

## 🧠 Check Yourself
1. You wrote `EmployeeService s = new EmployeeService();` and called `s.createEmployee(...)`. Why do you get a NullPointerException?
<details><summary>Answer</summary>You created a plain object, not a Spring bean, so Spring never injected <code>employeeRepository</code>. It is still <code>null</code>.</details>

2. If the constructor throws, does the `System.out.println` before the exception still run?
<details><summary>Answer</summary>Yes. The object's memory is already allocated and the code runs line by line until the exception. The bean is just never registered.</details>

3. What does `@Repository` give you that `@Component` doesn't?
<details><summary>Answer</summary>Persistence exception translation: database-specific exceptions become Spring's <code>DataAccessException</code> hierarchy.</details>
