# 08 — Inversion of Control (IoC) & the IoC Container

[⬅ Previous: MVC](07-mvc-architecture.md) | [Index](00-README.md) | [Next: Beans ➡](09-beans-and-stereotype-annotations.md)

---

## Definitions

> **Inversion of Control (IoC)**: when you **hand over the responsibility** of doing something to **another entity** instead of doing it yourself. In Spring, **you stop creating and managing objects with `new`**, and **Spring creates and manages them for you**.

> **IoC Container**: the place in memory where Spring **keeps all the objects (beans) it has created**, each stored under a name.

> **ApplicationContext**: the Java **interface** that represents the IoC container. You use it to ask the container for beans.

**Pillar 1 of Spring** (from the instructor's notes).

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- We can access all the beans present in the **IoC container** using an interface known as **ApplicationContext**.
- Just as a critical section is symbolised by the `synchronized` keyword, the **IoC container is symbolised by ApplicationContext**.

**Instructor's notes (`notes.txt`):**
- Spring Boot has 2 main pillars. **1. Inversion of Control**: when you delegate the responsibility of doing something to another entity instead of doing it yourself, it's known as inversion of control.
  - Example: you want to go to your office. Two options: (1) take a cab, where you sit idle and someone else drives for you; (2) drive your own car to the office.
- All the beans/objects created by Spring Boot are kept in a container known as the **IoC container**.

---

## 1. The cab analogy (from class)

You want to go to the office. You have two options:

```mermaid
flowchart TB
    G["Goal: reach the office"]
    G --> OWN["Option 1: drive your own car"]
    G --> CAB["Option 2: book a cab"]
    OWN --> O1["YOU drive, find parking,<br/>fill fuel, do the servicing<br/>👉 you are in control"]
    CAB --> C1["The DRIVER does all that,<br/>you just sit and arrive<br/>👉 control is INVERTED"]
```

| | Without IoC (drive yourself) | With IoC (cab) |
|---|---|---|
| Who creates objects? | You: `new TestService()` | Spring |
| Who decides how many to create? | You | Spring (based on **scope**) |
| Who connects objects together? | You | Spring (**DI**, next topics) |
| Who manages their lifetime? | You | Spring |

**"Hollywood principle":** *Don't call us, we'll call you.* You don't call `new`. Spring creates your class and **calls** your methods when needed.

---

## 2. What Spring does at startup

```mermaid
flowchart TB
    A["main(): SpringApplication.run(...)"] --> B["Create the IoC container<br/>(ApplicationContext)"]
    B --> C["Component scan:<br/>find classes with @Component<br/>(directly or indirectly)"]
    C --> D["Create one object per class<br/>(singleton by default)"]
    D --> E["Inject dependencies<br/>(@Autowired)"]
    E --> F["Store in container<br/>name to object"]
    F --> G["App is ready ✅"]
```

With `logging.level.root=debug` (as in the class project) you can see lines like:
```
Creating shared instance of singleton bean 'testController'
```
That's IoC in action. **Spring** creates `TestController`, not you.

The proof from the class code: `TestController` has a constructor that logs. You never wrote `new TestController()` anywhere, yet the log prints at startup:
```java
TestController() {
    logger.info("Inside testController constructor, this - {}", this);
}
// log: Inside testController constructor, this - com.example.demo_beans.TestController@64412d34
```
And every request (`/greet`, `/greet2`) uses **the same** object `@64412d34`.

---

## 3. The IoC container is like a map

Internally, think of it as a `Map<String, Object>`. The bean name is the class name with a **lower-case first letter**:

```mermaid
flowchart LR
    subgraph CONTAINER["IoC Container (ApplicationContext)"]
        direction TB
        B1["demoBeansApplication -> DemoBeansApplication@1a2b"]
        B2["testController -> TestController@64412d34"]
        B3["otherController -> OtherController@5c6d"]
        B4["testService -> TestService@1a38ba58"]
        B5["demoConfiguration -> DemoConfiguration@7e8f"]
        B6["getMapper -> ObjectMapper@437e951d"]
    end
```

(The instructor's note: `{ name - demoController, class - DemoController.class }`.)

---

## 4. Using `ApplicationContext` yourself

> Like the `synchronized` keyword **symbolises** a critical section, **`ApplicationContext` symbolises the IoC container**. (From the notes.)

`SpringApplication.run()` **returns** the container:

```java
@SpringBootApplication
public class DemoBeansApplication {
    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(DemoBeansApplication.class, args);

        // 1. Get a bean by its type
        TestService ts = context.getBean(TestService.class);

        // 2. Get a bean by its name
        Object tc = context.getBean("testController");

        // 3. List the names of ALL beans in the container
        for (String name : context.getBeanDefinitionNames()) {
            System.out.println(name);
        }
    }
}
```

Inside any bean, you can also inject the container itself:
```java
@Autowired
private ApplicationContext context;
```

---

## 🗣️ How to explain it (if someone asks)

> **"What is Inversion of Control?"**
>
> "Inversion of Control means I **hand over control of creating and managing objects to the framework**. Normally my code creates its dependencies with `new`. With Spring, I just declare my classes as components, and Spring **creates them at startup**, decides how many instances to keep, wires them together, and manages their lifecycle. It's like taking a **cab instead of driving**: I say where I want to go, and the driver handles the driving."

> **"What is the IoC container / ApplicationContext?"**
>
> "It's where Spring **keeps all the beans** it has created, each under a name. `ApplicationContext` is the interface that represents it. `SpringApplication.run()` returns it, and I can call `getBean()` on it to fetch any bean."

**Likely follow-ups:**
- **"IoC vs DI?"** IoC is the **principle**: the framework controls object creation. DI is **how Spring implements it**: it gives each object the dependencies it needs.
- **"When are beans created?"** Singleton beans are created **at application startup**, on the main thread.

---

## ✅ Key takeaways
- **IoC** = Spring creates and manages your objects instead of you using `new`.
- These Spring-managed objects are called **beans** ([09](09-beans-and-stereotype-annotations.md)).
- All beans live in the **IoC container**, which is represented by **`ApplicationContext`**.
- Beans are created at **startup** (for singletons), on the main thread.

[⬅ Previous](07-mvc-architecture.md) | [Index](00-README.md) | [Next: Beans ➡](09-beans-and-stereotype-annotations.md)
