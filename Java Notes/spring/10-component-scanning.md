# 10 — Component Scanning

[⬅ Previous: Beans](09-beans-and-stereotype-annotations.md) | [Index](00-README.md) | [Next: Dependency Injection ➡](11-dependency-injection.md)

---

## Definitions

> **Component scanning**: the step at **startup** where Spring **walks through your packages**, finds every class with `@Component` (directly or indirectly), and registers it as a bean.

> **Base package**: the package where scanning **starts**. By default it is the package of the class marked `@SpringBootApplication`. **All its sub-packages are included.**

> **@ComponentScan**: an annotation to **tell Spring exactly which packages to scan**.

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- By default, Spring Boot processes all the classes in the **base package**, e.g. `com.example.demo`.
- If we create a new package like `my_test_pkg` and add a controller there, Spring Boot won't consider it, and no bean/object will be created. Even if we write an API in it, it won't be called.
- For that package to count as a valid package, we need to specify it in the Spring Boot application as `@ComponentScan(basePackages = "that_pkg")`. ⚠️ *(this **replaces** the default scan, so list your main package too. See §2)*

---

## 1. Default behaviour

`@SpringBootApplication` already includes `@ComponentScan`. With no settings, it scans **the main class's package and everything below it**.

The main class is in `com.example.demo_beans`:

```mermaid
flowchart TB
    ROOT["src/main/java"]
    ROOT --> CE["com.example<br/>❌ NOT scanned (parent package)"]
    CE --> DB["com.example.demo_beans<br/>✅ SCANNED (base package)<br/>DemoBeansApplication, TestController, TestService..."]
    DB --> SUB["com.example.demo_beans.controller<br/>✅ SCANNED (sub-package)"]
    ROOT --> MY["my_test_pkg<br/>❌ NOT scanned (outside the base package)"]
```

Think of the scan like a **torch that only lights up the room you stand in and the rooms inside it**. A room down the hallway stays dark.

### The class experiment
1. Create package `my_test_pkg` (outside `com.example.demo_beans`).
2. Put a `@RestController` with a `@GetMapping` inside it.
3. Start the app → **no bean is created** for it, and calling its API gives **404**.

---

## 2. Fixing it with `@ComponentScan`

```java
@SpringBootApplication
@ComponentScan(basePackages = {"com.example.demo_beans", "my_test_pkg"})
public class DemoBeansApplication { ... }
```

or, the same thing written inside `@SpringBootApplication`:

```java
@SpringBootApplication(scanBasePackages = {"com.example.demo_beans", "my_test_pkg"})
public class DemoBeansApplication { ... }
```

### ⚠️ The trap: listing only the new package

The class code has this commented out:
```java
//@ComponentScan(basePackages = "my_test_pkg")
```

If you write **only** `"my_test_pkg"`, you **replace** the default scan instead of adding to it. Spring then **stops** scanning `com.example.demo_beans`, so `TestController`, `TestService` and the rest **disappear**!

```mermaid
flowchart LR
    A["@ComponentScan(basePackages = my_test_pkg)"] --> R1["my_test_pkg ✅<br/>com.example.demo_beans ❌<br/>your old APIs give 404!"]
    B["@ComponentScan(basePackages = both packages)"] --> R2["my_test_pkg ✅<br/>com.example.demo_beans ✅"]
```

✅ **Always list your main package too.**

---

## 3. Best practice

Put the `@SpringBootApplication` class in the **root package** of your project, and create every other package **under** it:

```
com.example.demo_beans            <- DemoBeansApplication.java lives here
├── controller
├── service
├── repository
└── model
```

Then you never need `@ComponentScan` at all.

---

## 🗣️ How to explain it (if someone asks)

> **"What is component scanning?"**
>
> "At startup, Spring **scans packages** for classes annotated with `@Component` or its specialisations, and registers them as beans. By default, `@SpringBootApplication` scans **its own package and all its sub-packages**. A class outside that area isn't picked up: no bean is created, and its endpoints return **404**. I can add packages with `@ComponentScan(basePackages = ...)` or `scanBasePackages`. That **replaces** the default, so I include the main package as well. Best practice is to put the main class in the **root package**, so you never need it."

**Likely follow-ups:**
- **"My new controller returns 404. Why?"** Check that it's under the main class's package and has `@RestController` (not just `@Component`).
- **"Which annotation does the scanning?"** `@ComponentScan`, which is already included inside `@SpringBootApplication`.

---

## ✅ Key takeaways
- Spring scans the **main class's package + its sub-packages** by default.
- Classes outside it are **ignored**: no bean, and their APIs give 404.
- `@ComponentScan(basePackages = ...)` **replaces** the default, so include your main package as well.
- Best practice: keep the main class at the top of the package tree.

[⬅ Previous](09-beans-and-stereotype-annotations.md) | [Index](00-README.md) | [Next: Dependency Injection ➡](11-dependency-injection.md)
