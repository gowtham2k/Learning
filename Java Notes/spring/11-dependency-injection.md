# 11 — Dependency Injection (DI)

[⬅ Previous: Component Scanning](10-component-scanning.md) | [Index](00-README.md) | [Next: Types of DI ➡](12-types-of-dependency-injection.md)

---

## Definitions

> **Dependency**: if class **A needs class B** to do its job, then B is a **dependency** of A.
> Example: `TestController` calls `testService.createPerson(...)`, so **`TestService` is a dependency of `TestController`**.

> **Dependency Injection (DI)**: instead of a class **creating** its dependencies itself (with `new`), the dependencies are **given (injected) to it from outside**. In Spring, the container hands over a bean that it **already created** through IoC.
> *"Injection of a dependency / using an object reference which is already created by Spring Boot (by IoC) in some other class."* (instructor's notes)

> **@Autowired**: the annotation that tells Spring *"inject a matching bean here"*.

**Pillar 2 of Spring.** IoC **creates** the objects. DI **connects** them.

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- If we don't have dependency injection, we might create the object of a service in the controller like this:
  ```java
  DemoService ds = new DemoService();
  ds.doSomething();
  ```
  Here a new object is created for every API call. How can we fix this?
- We can move it to the top of the class: `private DemoService ds = new DemoService();`. Now only one object will be created, but how? *(will check it)*
  > ✅ **Answer to "will check it":** the field initialiser runs **once each time a controller object is created**. The controller is a **singleton**, created once at startup, so you get one `DemoService` per controller. But each controller class makes **its own** copy, and it isn't a Spring bean.
- How can we tell Spring to create this object? For that we use:
  ```java
  @Autowired
  private DemoService ds;
  ```
- If we make changes in this object, the changes are reflected everywhere, because they all use a single object.
- Dependency injection is used for classes where you **only need to invoke the functions**.
- We will not `@Autowire` data objects/models. Models are created by the developer on the fly using `new`.
- By default it will be **singleton**.
- We may think of using `static` methods instead. But if we want different objects, or need to work with data objects/models, that can't be achieved with static. That's an advantage of dependency injection.
- In OOP we should not use the `static` keyword for functions that work with member variables. Use it only for functions that don't depend on member variables.

**Instructor's notes (`notes.txt` / code comments):**
- **2. Dependency Injection**: injection of a dependency, i.e. using an object reference that Spring Boot has **already created** (through IoC) in some other class, is known as dependency injection.
- "`@Autowired` symbolises dependency injection: inject/attach the object created by Spring during application startup to this variable in this class."

---

## 1. Phone charger analogy

```mermaid
flowchart LR
    subgraph NODI["Without DI"]
        P1["Phone with a charger<br/>soldered inside<br/>(new inside the class)"]
    end
    subgraph WITHDI["With DI"]
        P2["Phone with a charging PORT"] --- C2["Any charger is plugged in<br/>from outside (by Spring)"]
    end
```

- **Without DI**, the phone builds its own charger. To change the charger, you have to open the phone.
- **With DI**, the phone just has a **port**. Whoever owns it plugs in the charger. The phone doesn't care how it was made.

---

## 2. Three steps from the notes: from `new` to `@Autowired`

### Step 1: `new` inside the method ❌
```java
@GetMapping("/person-details")
public Person getDetails(...) {
    TestService ds = new TestService();   // a NEW object on EVERY API call
    return ds.createPerson(id, name);
}
```
1000 API calls = 1000 objects created and thrown away. Wasteful.

### Step 2: `new` as a field ⚠️
```java
private TestService testService = new TestService();   // one per controller object
```
Better: one object. **But** `TestController` and `OtherController` each create **their own** copy, the class is **tightly coupled** to `TestService`, and you can't swap it for a fake one in tests.

### Step 3: let Spring inject it ✅
```java
@Autowired
private TestService testService;   // Spring plugs in the bean it already created
```

```mermaid
flowchart TB
    subgraph S1["Step 1: new in method"]
        R1["call 1"] --> N1["TestService#1"]
        R2["call 2"] --> N2["TestService#2"]
        R3["call 3"] --> N3["TestService#3"]
    end
    subgraph S3["Step 3: @Autowired (singleton bean)"]
        TC["TestController"] --> ONE["ONE TestService bean<br/>in IoC container"]
        OC["OtherController"] --> ONE
        DC["DemoController"] --> ONE
    end
```

---

## 3. What happens at startup

```mermaid
sequenceDiagram
    participant SB as Spring (startup)
    participant CT as IoC Container
    participant TS as TestService
    participant TC as TestController
    SB->>TS: new TestService()
    SB->>CT: store as "testService"
    SB->>TC: new TestController()
    SB->>CT: TestController needs a TestService (@Autowired)
    CT-->>SB: here is testService
    SB->>TC: testController.testService = testService bean
    SB->>CT: store as "testController"
```

> Notes: *"`@Autowired` symbolizes dependency injection: attach the object created by Spring during application startup to this variable in this class."*

---

## 4. Shared object means shared changes

With a singleton bean, every class gets **the same object**. So:

> *If we make changes in this object, the changes will be reflected in all places, as they all use the single object.* (notes)

```java
// TestController
this.testService.setServiceName("test");
// OtherController
this.testService.setServiceName("other");
// Both point to the SAME object, so whoever ran last wins!
```

That's why: **DI is used for classes where you only need to call functions** (stateless workers), **not** for holding data. Data objects (`Person`) are created with `new`. See [09 — Beans](09-beans-and-stereotype-annotations.md) and the thread-safety section in [14 — Bean Scopes](14-bean-scopes.md).

---

## 5. "Why not just make the methods `static`?"

A common beginner question in class. `static` also avoids creating objects, so why bother with DI?

| | `static` methods | DI (beans) |
|---|---|---|
| Number of objects | No object at all | **You choose**: singleton or prototype ([14](14-bean-scopes.md)) |
| Swap the implementation (e.g. a fake for tests) | ❌ Hard-wired: `TestService.createPerson()` | ✅ Inject a different bean or a mock |
| Use other beans inside | ❌ Awkward | ✅ Just inject them too |
| Object-oriented | ❌ Not really | ✅ Yes |

> Notes: *"In OOP we should not use `static` for functions that work with member variables. Use `static` only for functions that don't depend on object state"* (for example a utility like `Math.max`).

---

## 6. `@Autowired` vs `@Inject`

| | `@Autowired` | `@Inject` |
|---|---|---|
| Comes from | Spring (`org.springframework...`) | Java standard JSR-330 (`javax.inject`) |
| Works in Spring? | ✅ | ✅ (needs the `javax.inject` dependency) |
| Extra option | `@Autowired(required = false)` | — |

Same purpose. In Spring projects, `@Autowired` is the usual choice.

---

## 🗣️ How to explain it (if someone asks)

> **"What is dependency injection?"**
>
> "Dependency injection means a class **doesn't create the objects it depends on**. They're **given to it from outside**. In Spring, the container creates the beans at startup and **injects** them wherever they're needed, either with `@Autowired` or, preferably, through the **constructor**. For example, my `TestController` needs a `TestService`. Instead of writing `new TestService()`, I declare it, and Spring hands over the bean. The benefits: **loose coupling**, **one shared instance** instead of creating objects again and again, and **easy testing**, because I can inject a mock instead of the real class."

**Likely follow-ups:**
- **"Why not just use `new`?"** My class would be tied to one concrete class, I'd create objects repeatedly, and I couldn't swap in a mock for tests.
- **"Why not make the methods `static`?"** Static can't be swapped or mocked, can't use scopes, and isn't object-oriented. DI gives me control over the number of instances and makes testing easy.
- **"`@Autowired` vs `@Inject`?"** Same purpose. `@Autowired` is Spring's own annotation, and `@Inject` is the Java standard (JSR-330). Spring supports both.
- **"What happens if two classes change the same injected bean?"** It's the same singleton object, so both see the change. That's why beans should be **stateless**.

---

## ✅ Key takeaways
- A **dependency** is a class your class needs. **DI** means it is given to you instead of you creating it.
- `@Autowired` asks Spring to plug in an existing bean.
- Singleton beans are **shared**, so keep them **stateless**.
- Prefer DI over `static`: it lets you control the number of objects, swap implementations and test easily.

[⬅ Previous](10-component-scanning.md) | [Index](00-README.md) | [Next: Types of DI ➡](12-types-of-dependency-injection.md)
