# 12 — Types of Dependency Injection

[⬅ Previous: Dependency Injection](11-dependency-injection.md) | [Index](00-README.md) | [Next: @Value ➡](13-value-annotation.md)

---

## Definitions

> **Field injection**: `@Autowired` is written **on a field** of a class that is itself a component.

> **Constructor injection**: the dependency is received as a **constructor parameter**. (`@Autowired` on the constructor is optional when there is only one constructor.)

> **Setter injection**: `@Autowired` is written **on a setter method**. Spring creates the object first and then calls the setter with the bean.

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- `@Autowired private static TestService ts;`: here autowiring won't apply.
- Whenever we use DI, we never make the field `static`. A static field will not be injected as a dependency.
- The application will start, but the value will be **null**.
- If Spring Boot sees the `static` keyword, it won't apply `@Autowired`, even if we write it.
- `private static TestService ts = new TestService();`: here also autowiring won't happen.
- What happens when we have `@Autowired` on a member variable (field injection) and also use constructor injection? *(answered in §5)*
- If we have one constructor, we don't need to write `@Autowired`. When we have **more than one** constructor, Spring Boot is in a dilemma about which constructor to choose, and throws a "no default constructor" error. In this scenario we have to put `@Autowired` on the constructor we want.
- We should **always use constructor injection** whenever we want to do something inside the constructor with the value/dependency that is being injected.
- If we want any variable's value inside a constructor, there is no other way apart from constructor injection.
- If we don't want to work with the variable inside the constructor, we can use either field injection or constructor injection.

**Instructor's notes (`notes.txt` / code comments):**
- There are 3 types of dependency injection:
  1. **Field injection**: when the `@Autowired` annotation is written on top of a field, in a class that is itself a component.
  2. **Constructor injection**: when the `@Autowired` annotation is written on top of the constructor of a class that takes another class's bean as an argument.
  3. **Setter injection**: *(left blank, filled in below in §1)*
- Order: (1) any value assigned to a member variable at declaration → (2) the constructor is called → (3) all field injections take place.

---

## 1. The three styles side by side

```mermaid
flowchart LR
    SP["Spring has a<br/>TestService bean"] -- "1. puts it straight<br/>into the field" --> F["Field injection"]
    SP -- "2. passes it to<br/>the constructor" --> C["Constructor injection"]
    SP -- "3. calls<br/>setTestService(...)" --> S["Setter injection"]
```

### 1) Field injection
```java
@RestController
public class TestController {
    @Autowired
    private TestService testService;
}
```
✅ Short. ❌ The field is still `null` **inside the constructor** (see section 2), and you can't make it `final`.

### 2) Constructor injection
```java
@RestController
public class OtherController {
    private final TestService testService;

    // @Autowired is optional here, because there is only ONE constructor
    OtherController(TestService testService) {
        this.testService = testService;          // never null here ✅
        logger.info("testService - {}", testService);
    }
}
```
✅ The dependency is available **inside the constructor**. The field can be `final`. It's easy to test with `new OtherController(fakeService)`.

### 3) Setter injection
Your notes left this one blank, so here it is. Spring first creates the object with the constructor, then calls the setter and passes in the bean:

```java
@RestController
public class OtherController {
    private TestService testService;

    @Autowired                                     // Spring calls this AFTER the constructor
    public void setTestService(TestService testService) {
        this.testService = testService;
    }
}
```
✅ Good for **optional** dependencies, or ones you may want to change later. ❌ The dependency is still `null` inside the constructor (same as field injection).

---

## 2. Order of object creation (very important!)

From the comments in `OtherController.java`:
1. Values assigned to member variables **at declaration** (e.g. `= new TestService()`)
2. The **constructor** runs
3. **Field injections** (and setter injections) happen

```mermaid
sequenceDiagram
    participant SP as Spring
    participant OC as OtherController object
    SP->>OC: 1. Field initialisers run (e.g. count = 5)
    SP->>OC: 2. Constructor runs
    Note over OC: @Autowired FIELDS are still NULL here ❗<br/>Constructor PARAMETERS are ready ✅
    SP->>OC: 3. Field injection: testService = bean
    SP->>OC: 3b. Setter injection: setTestService(bean)
    Note over OC: Object fully ready ✅
```

### What goes wrong with field injection
```java
@Autowired
private TestService testService;

OtherController() {
    logger.info("this.testService - {}", this.testService);  // prints null
    testService.setServiceName("x");                           // NullPointerException 💥
}
```

> **Rule (from the notes):** if you want to **use the dependency inside the constructor**, constructor injection is the **only** way. If you don't need it in the constructor, field or constructor injection both work. **Constructor injection is recommended in most cases.**

---

## 3. Constructor rules: how Spring picks a constructor

```mermaid
flowchart TB
    A["How many constructors<br/>does the class have?"] --> ONE{"Exactly ONE"}
    A --> MANY{"MORE than one"}
    ONE --> U1["Spring uses it.<br/>@Autowired NOT needed"]
    MANY --> Q{"Is one marked @Autowired?"}
    Q -- Yes --> U2["Spring uses that one ✅"]
    Q -- No --> D{"Is there a no-arg<br/>constructor?"}
    D -- Yes --> U3["Spring uses the no-arg one"]
    D -- No --> FAIL["❌ Application fails<br/>No default constructor found<br/>(Spring can't decide)"]
```

### Class quiz: two constructors, no `@Autowired`
```java
OtherController(TestService testService) { ... }
OtherController(@Value("${my-app.count.value}") Integer count) { ... }
```
- (1) the `TestService` one is called?
- (2) the `Integer` one is called?
- **(3) the application fails, because Spring is in a dilemma ✅**

Fix: put `@Autowired` on the constructor you want Spring to use.

### Other constructor gotchas
- **Every constructor parameter must be something Spring can provide**: a bean, or a value marked with `@Value`.
  `OtherController(Integer count)` **without** `@Value` → fails: `required a bean of type 'java.lang.Integer' that could not be found.`
- **Java rule:** once you write any constructor with parameters, Java **stops** giving you the free default (no-arg) constructor. *"Parameterised constructor hides the default constructor."* (class code)

---

## 4. Static fields are NEVER injected

```java
@Autowired
private static TestService ts;     // Spring IGNORES this
```

Class quiz: what happens?
- (1) Application fails, because autowiring won't happen
- **(2) Application starts, but `ts` is `null`, because it's a static field and no injection takes place ✅**
- (3) Application starts and `ts` is not null

Spring only logs: `Autowired annotation is not supported on static fields`. You get a `NullPointerException` later, when you use `ts`.

```java
private static TestService ts = new TestService();   // also NOT injection,
                                                     // just a normal object you created
```

**Why?** DI works on **objects** (instances). A `static` field belongs to the **class**, not to the bean object Spring is building.

---

## 5. Using field AND constructor injection on the same field

```java
@Autowired                       // "redundant if you are injecting via constructor as well"
private TestService testService;

@Autowired
OtherController(TestService testService) { this.testService = testService; }
```
Both work, but the field is set **twice** (constructor first, then field injection). Pick **one** style.

---

## 6. Comparison

| | Field | Constructor | Setter |
|---|---|---|---|
| Available inside constructor | ❌ null | ✅ | ❌ null |
| Can be `final` | ❌ | ✅ | ❌ |
| Easy to unit test without Spring | ❌ | ✅ | ⚠️ |
| Dependencies visible at a glance | ⚠️ hidden | ✅ in the signature | ⚠️ |
| Best for | Quick demos | **Most cases (recommended)** | Optional dependencies |

---

## 🗣️ How to explain it (if someone asks)

> **"What are the types of dependency injection, and which do you prefer?"**
>
> "There are three. **Field injection**: `@Autowired` on the field. **Setter injection**: `@Autowired` on a setter method. **Constructor injection**: the dependencies come in as constructor parameters. I prefer **constructor injection**, because the dependencies can be `final`, they are **never null**, even inside the constructor, they're **visible in the signature**, and I can unit-test the class with a plain `new` and mocks, without Spring. Setter injection suits **optional** dependencies. Field injection is short, but it hides dependencies and only happens **after** the constructor runs."

**Likely follow-ups:**
- **"Can you `@Autowired` a static field?"** No. Spring injects into **objects**, and a static field belongs to the **class**. Spring ignores it, the app still starts, and the field stays **null**, which causes an NPE when it's used.
- **"What if a class has several constructors?"** With one constructor, Spring uses it automatically. With several, I mark one with `@Autowired`. Otherwise Spring looks for a no-arg constructor and **fails to start** if there isn't one.
- **"Why is my `@Autowired` field null inside the constructor?"** Because the order is field initialisers → constructor → field injection. The field isn't injected yet. Use constructor injection.

---

## ✅ Key takeaways
- Three styles: **field**, **constructor**, **setter**.
- Order: field initialisers → constructor → field/setter injection. So `@Autowired` fields are **null inside the constructor**.
- One constructor → no `@Autowired` needed. Several → mark one with `@Autowired`, or the app fails.
- `@Autowired` on a **static** field is ignored, which leads to null and an NPE later.
- Prefer **constructor injection**.

[⬅ Previous](11-dependency-injection.md) | [Index](00-README.md) | [Next: @Value ➡](13-value-annotation.md)
