# 09 — Beans & Stereotype Annotations

[⬅ Previous: IoC](08-inversion-of-control.md) | [Index](00-README.md) | [Next: Component Scanning ➡](10-component-scanning.md)

---

## Definitions

> **Bean**: an object that is **created, owned and managed by the Spring IoC container**. *"A bean is nothing but a Spring Boot created object."* (from the class code)

> **@Component**: the **generic** annotation that tells Spring *"create an object of this class during application startup and keep it in the container"*.

> **Stereotype annotations**: **specialised versions** of `@Component` (`@Controller`, `@RestController`, `@Service`, `@Repository`, `@Configuration`). They still make a bean, **plus** they tell Spring the **role** of the class.

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- *(whiteboard diagram)* **Component**: a generic annotation used to let Spring Boot know about **object creation during application startup**. Controller, Configuration and Repository are built on Component. RestController is built on Controller.
- A class with `@RestController` on top is considered the class that holds the **API contracts**, i.e. the landing page after the dispatcher servlet redirects the request.
- Specific entities require specific annotations, placed on top of a class, a function, or an attribute/variable.
- **Every class that has `@Component`, directly or indirectly, acts as a bean.**
- We will not `@Autowire` data objects/models. Models are created by the developer on the fly using the `new` keyword.

**Instructor's notes (`notes.txt` / code comments):**
- Whenever you want an object of a class to be created during application startup, you need to make it a valid bean by putting `@Component` on top of it, either directly or indirectly.
- `TestController (@RestController) --> @Controller --> @Component`
- `DemoBeansApplication (@SpringBootApplication) --> @SpringBootConfiguration --> @Configuration --> @Component`
- "Bean is nothing but a Spring Boot created object."

---

## 1. Same class, bean or not a bean?

Whether an object is a bean depends on **who created it**, not on the class:

```mermaid
flowchart LR
    P["class Person"] --> A["Spring created it at startup<br/>Person@64412d34<br/>✅ BEAN (lives in container)"]
    P --> B["Developer wrote new Person()<br/>Person@272eff6<br/>❌ NOT a bean, just a normal object"]
```

(These hash codes are from the comments in `Person.java`.)

---

## 2. How to make a class a bean

> *Whenever you want an object of a class to be created during the application startup, put **`@Component`** on top of it, **directly or indirectly**.* (instructor's notes)

"**Indirectly**" means: the class uses an annotation that **itself carries** `@Component` (see [03 — Annotations](03-annotations-and-reflection.md) for how annotations can carry other annotations).

```mermaid
flowchart BT
    RC["@RestController"] --> CT["@Controller"]
    CT --> COMP["@Component<br/>(the root)"]
    SV["@Service"] --> COMP
    RP["@Repository"] --> COMP
    CF["@Configuration"] --> COMP
    SBC["@SpringBootConfiguration"] --> CF
    SBA["@SpringBootApplication"] --> SBC
```

Chains from the instructor's notes:
```
TestController (@RestController) --> @Controller --> @Component
DemoBeansApplication (@SpringBootApplication) --> @SpringBootConfiguration --> @Configuration --> @Component
```
So even your **main class** is a bean!

---

## 3. What each stereotype adds

| Annotation | Put it on | Extra meaning on top of `@Component` |
|------------|-----------|--------------------------------------|
| `@Component` | Any general helper class | Nothing extra. Just "create me" |
| `@Controller` | Web controllers | Spring MVC scans its methods for `@GetMapping`... |
| `@RestController` | REST API controllers | `@Controller` + `@ResponseBody` |
| `@Service` | Business logic classes | Only a **label** for readability (no extra behaviour today) |
| `@Repository` | Database access classes | Converts database exceptions into Spring's exceptions |
| `@Configuration` | Classes with `@Bean` methods | Special proxy so `@Bean` methods return the container's beans ([15](15-configuration-and-bean.md)) |

### "Why not just use `@Component` everywhere?"
Because **specific Spring features look for specific annotations**:
- The request-mapping machinery (behind the DispatcherServlet) only registers URLs from classes marked **`@Controller`**.
- If you used only `@Component` on `TestController`, Spring **would still create the object**, but `/greet` would return **404**, because no one registered its URLs.

```mermaid
flowchart LR
    X["class TestController<br/>with @GetMapping methods"] --> Q{"Which annotation<br/>is on the class?"}
    Q -- "@Component" --> A["Bean created ✅<br/>URLs NOT registered ❌<br/>/greet gives 404"]
    Q -- "@RestController" --> B["Bean created ✅<br/>URLs registered ✅<br/>/greet works"]
```

> *Specific entities require specific annotations, defined on top of a class, function or attribute.* (from the notes)

---

## 4. What should be a bean, and what should NOT?

```mermaid
flowchart TB
    Q{"What kind of class is it?"}
    Q -- "WORKER: has methods you call,<br/>no per-user data<br/>e.g. Controller, Service, Repository, ObjectMapper" --> BEAN["Make it a BEAN<br/>let Spring create it<br/>use @Autowired"]
    Q -- "DATA: holds values for one request or user<br/>e.g. Person, Order, PersonCreateRequest" --> NEW["NOT a bean<br/>create it with new<br/>when you need it"]
```

> *We will not `@Autowire` data objects/models. Models are created by the developer on the fly using `new`.* (from the notes)

**Why?** A bean is **shared** (one object by default). If `Person` were a bean, every request would share the **same** person, so user A's name would overwrite user B's! That's why `TestService.createPerson()` does `new Person()` each time.

---

## 5. What if a needed bean is missing?

Class demo: remove `@Service` from `TestService`, while `TestController` still has `@Autowired TestService`:

```
***************************
APPLICATION FAILED TO START
***************************
Description:
Field testService in com.example.demo_beans.TestController required a bean of type
'com.example.demo_beans.TestService' that could not be found.
```

```mermaid
flowchart LR
    A["TestController needs TestService<br/>(@Autowired)"] --> B{"Is TestService a bean?"}
    B -- "Yes (@Service present)" --> OK["Inject it ✅"]
    B -- "No (annotation removed)" --> FAIL["Application FAILS to start ❌"]
```

---

## 6. Bonus: default values of fields
When any object is created (by Spring or with `new`), fields that weren't assigned get **default values**. From `Person.java`:

```java
private int id;                    // 0
private String name;               // null
private boolean isSeniorCitizen;   // false
```

---

## 🗣️ How to explain it (if someone asks)

> **"What is a Spring bean?"**
>
> "A bean is an **object that's created and managed by the Spring IoC container** instead of by me with `new`. I make a class a bean by putting `@Component`, or one of its specialisations like `@Service` or `@RestController`, on it. Or I return the object from a `@Bean` method. Spring creates it, stores it in the container, and injects it wherever it's needed."

> **"`@Component` vs `@Service` vs `@Repository` vs `@Controller`?"**
>
> "All of them make the class a bean. The other three are **specialisations of `@Component`** and add meaning. `@Controller` marks a web controller, so its request mappings get registered. `@Repository` marks data-access code and translates database exceptions. `@Service` marks business logic and is mainly for readability. Using the right one matters, because some Spring features look for **that specific annotation**."

**Likely follow-ups:**
- **"Should every class be a bean?"** No. Stateless **worker** classes (controllers, services, repositories) are beans. **Data** classes like `Person` or `Order` are created with `new` per request. Otherwise every user would share the same object.
- **"What if a required bean is missing?"** The application **fails to start** with "required a bean of type ... that could not be found".

---

## ✅ Key takeaways
- A **bean** = an object created and managed by Spring.
- Make a class a bean with `@Component`, **directly or indirectly** (`@Service`, `@RestController`...).
- Use the **specific** stereotype: features like URL mapping only work with the right one.
- Beans are for **workers** (services, controllers). **Data/models** are created with `new`.

[⬅ Previous](08-inversion-of-control.md) | [Index](00-README.md) | [Next: Component Scanning ➡](10-component-scanning.md)
