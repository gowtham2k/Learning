# 14 — Bean Scopes

[⬅ Previous: @Value](13-value-annotation.md) | [Index](00-README.md) | [Next: @Configuration & @Bean ➡](15-configuration-and-bean.md)

---

## Definitions

> **Bean scope**: a rule that tells Spring **how many objects** of a bean to create, and **how long** they live.

> **Singleton scope (default)**: **only one object** of the bean exists in the container. Everyone who asks gets **the same object**.

> **Prototype scope**: a **new object is created every time** the bean is requested from the container (every injection point, every `getBean()` call).

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- **Singleton**: only one object is created for a class. ⚠️ *(more precisely, one object **per bean in the Spring container**. You can still create others yourself with `new`. See §4)*
- By default it will be singleton.

**Instructor's notes (`notes.txt` / class code):**
- By default the bean scope is **singleton**. It can be changed to other scopes as well, like **prototype**: on every injection request, a new instance is created.
- All the beans/objects created by Spring Boot are kept in a container known as the IoC container.
- `TestService` comment: singleton → prototype means *"as many times as this object needs to be injected, that many instances are created"*. Singleton: TestController = t1, OtherController = t1, DemoController = t1. Prototype: t1, t2, t3.

---

## 1. Analogy: office printer vs paper cups

```mermaid
flowchart LR
    subgraph SING["Singleton = the office printer"]
        E1["Employee A"] --> PR["ONE printer<br/>shared by everyone"]
        E2["Employee B"] --> PR
        E3["Employee C"] --> PR
    end
    subgraph PROTO["Prototype = paper cups"]
        F1["Employee A"] --> C1["cup 1"]
        F2["Employee B"] --> C2["cup 2"]
        F3["Employee C"] --> C3["cup 3"]
    end
```

---

## 2. The example from `TestService.java`

```java
@Service
@Scope("prototype")      // remove this line for the default (singleton)
public class TestService { ... }
```

The comments in the class code:

| Who injects `TestService` | Singleton | Prototype |
|---------------------------|-----------|-----------|
| `TestController` | t1 | t1 |
| `OtherController` | t1 | **t2** |
| `DemoController` | t1 | **t3** |

```mermaid
flowchart TB
    subgraph S["@Scope singleton (default)"]
        A1["TestController"] --> T1["TestService t1"]
        A2["OtherController"] --> T1
        A3["DemoController"] --> T1
    end
    subgraph P["@Scope prototype"]
        B1["TestController"] --> P1["TestService t1"]
        B2["OtherController"] --> P2["TestService t2"]
        B3["DemoController"] --> P3["TestService t3"]
    end
```

> *Prototype: as many times as this object needs to be injected, that many instances are created.* (class code comment)

---

## 3. ⚠️ The big gotcha: prototype inside a singleton

The instructor's notes contain this log:
```
otherController - TestService@1a38ba58   // TestService@1a38ba58
testController  - TestService@1e53135d   // TestService@1e53135d
```

- The two controllers have **different** TestService objects → because `TestService` is **prototype** ✅
- But **each controller keeps the same one on every API call**. Why isn't a new one created per call?

Because **injection happens only once**, when the singleton controller is created at startup. After that, the controller just keeps the reference.

```mermaid
sequenceDiagram
    participant SP as Spring (startup)
    participant TC as TestController (singleton)
    participant C as Client
    SP->>TC: create TestController
    SP->>TC: inject NEW TestService@1e53135d (prototype)
    Note over SP,TC: Injection is DONE. It never happens again.
    C->>TC: API call 1
    TC->>TC: uses TestService@1e53135d
    C->>TC: API call 2
    TC->>TC: uses TestService@1e53135d (same!)
```

> The class summary puts it this way: *"The scope does not change how DI works. It only changes the number of objects created."*

### How to get a fresh prototype on every call
Ask the container each time, using `ObjectProvider`:
```java
@RestController
public class TestController {

    @Autowired
    private ObjectProvider<TestService> testServiceProvider;

    @GetMapping("/fresh")
    public String fresh() {
        TestService ts = testServiceProvider.getObject();  // NEW TestService every call
        return ts.toString();
    }
}
```
(`applicationContext.getBean(TestService.class)` also works.)

---

## 4. When is each one created?

| | Singleton | Prototype |
|---|---|---|
| Created | **At startup** (eagerly) | **When requested** (lazily) |
| How many | 1 per container | 1 per request to the container |
| Destroyed by Spring | Yes, when the app stops | No. Spring creates it and forgets it |
| Default? | ✅ Yes | No, you need `@Scope("prototype")` |

Web apps also have scopes like **`request`** (one per HTTP request) and **`session`** (one per user session). You'll meet them later.

> **Note:** a Spring "singleton" is **not** the classic "Singleton design pattern" (private constructor, `getInstance()`). It only means **one object per container**. You can still write `new TestService()` yourself, and that object just won't be a bean.

---

## 5. ⚠️ Thread safety: singletons are shared by all requests

Remember from [05](05-servlets-and-dispatcher-servlet.md): every request runs on its **own thread**, but they all use **the same singleton** bean.

`TestService` has a **mutable field** `serviceName`:

```mermaid
sequenceDiagram
    participant A as Thread A (request /person-details)
    participant TS as TestService (singleton)
    participant B as Thread B (request /greet2)
    A->>TS: setServiceName("test")
    B->>TS: setServiceName("other")
    A->>TS: getServiceName()
    TS-->>A: "other" ❗ Thread A sees B's value
```

✅ **Rule:** keep singleton beans **stateless**: no fields that change per request. Put per-request data in **local variables** or **new objects** (`new Person()`).

---

## 🗣️ How to explain it (if someone asks)

> **"What are bean scopes?"**
>
> "The scope decides **how many instances** Spring creates for a bean. **Singleton** is the default: **one shared instance** per container, created at startup. **Prototype** means a **new instance every time** the bean is requested from the container, i.e. at every injection point or `getBean()` call. Web applications also have **request** and **session** scopes. I change the scope with `@Scope("prototype")`."

**Likely follow-ups:**
- **"What happens when a prototype bean is injected into a singleton?"** It's injected **only once**, when the singleton is created, so the singleton keeps that same instance forever. To get a fresh one each time, use `ObjectProvider<T>.getObject()` or `applicationContext.getBean()`.
- **"Are singleton beans thread-safe?"** Spring doesn't make them thread-safe. All request threads share them, so I keep them **stateless**, with no fields that change per request.
- **"Is a Spring singleton the same as the Singleton design pattern?"** No. It means one instance **per container**. The class itself can still be instantiated with `new`.

---

## ✅ Key takeaways
- **Singleton** (default): one shared object. **Prototype**: a new object per request to the container.
- Set it with `@Scope("prototype")`.
- A prototype injected into a singleton is created **only once**. Use `ObjectProvider` to get a fresh one each time.
- Singletons are shared across threads, so **don't keep changing state in them**.

[⬅ Previous](13-value-annotation.md) | [Index](00-README.md) | [Next: @Configuration & @Bean ➡](15-configuration-and-bean.md)
