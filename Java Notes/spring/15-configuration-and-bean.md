# 15 — `@Configuration` & `@Bean`

[⬅ Previous: Bean Scopes](14-bean-scopes.md) | [Index](00-README.md) | [Next: Cheat Sheet ➡](16-cheat-sheet-and-quiz.md)

---

## Definitions

> **@Bean**: placed **on a method**. Spring calls the method **once** (for singleton scope) and registers the **returned object as a bean** in the container.

> **@Configuration**: placed **on a class** that contains `@Bean` methods. It is itself a bean (it carries `@Component`), and Spring wraps it in a special **proxy** so that its `@Bean` methods always go through the container.

> **Proxy**: a "stand-in" object that Spring generates at runtime (a **subclass** of your class, made with a library called CGLIB). It sits in front of your object and can **intercept** method calls.

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- `@Bean`?
- `@Configuration`? Any `@Bean` that we define in such a file acts as a bean with the default **singleton** scope, which we can change.
  ```java
  @Configuration
  public class DemoConfiguration {
      private static Logger logger = LoggerFactory.getLogger(DemoConfiguration.class);

      @Bean
      public ObjectMapper getMapper() {
          logger.info("Inside getObjectMapper... this - {}");
          return new ObjectMapper();
      }
  }
  ```
- With `@Configuration` and `@Bean`, the object is created **only once**. Next time, Spring doesn't create a new object and reuses the existing one. So the next time, `logger.info` also won't run.
- Any `@Configuration` class is a place where we can **declare all our beans**. Once a bean is defined, we can use it directly in any controller or service. We don't need to create an object of the configuration class and call the bean method ourselves.

---

## 1. The problem: how do I make a bean of a class I didn't write?

`ObjectMapper` comes from the Jackson **library**. You **can't open its source code and add `@Component`**.

```mermaid
flowchart LR
    Q{"Whose class is it?"}
    Q -- "MY class<br/>(TestService)" --> A["Put @Component / @Service<br/>on the class"]
    Q -- "LIBRARY class<br/>(ObjectMapper)" --> B["Write a @Bean method<br/>inside a @Configuration class<br/>that returns new ObjectMapper()"]
```

Think of it like a **restaurant with a supplier**: dishes you cook yourself go on the menu directly (`@Component`). For bought-in items like soft drinks, you write a **supply order** (the `@Bean` method) saying *"get one of these and put it in our fridge (the container)"*.

---

## 2. The class code

```java
@Configuration
public class DemoConfiguration {

    private static Logger logger = LoggerFactory.getLogger(DemoConfiguration.class);

    @Bean
    public ObjectMapper getMapper() {
        ObjectMapper om = new ObjectMapper();
        logger.info("Inside getObjectMapper... this - {}", om);
        return om;
    }
}
```

Now **any** controller or service can just ask for it. There's no need to create `DemoConfiguration` yourself or call the method:

```java
@RestController
public class DemoController {
    @Autowired
    private ObjectMapper objectMapper;    // Spring injects the bean from getMapper()
}
```

```mermaid
sequenceDiagram
    participant SP as Spring (startup)
    participant CFG as DemoConfiguration
    participant CT as IoC Container
    participant DC as DemoController
    SP->>CFG: call getMapper()
    CFG-->>SP: ObjectMapper@437e951d  (log printed ONCE)
    SP->>CT: store as bean "getMapper"
    SP->>DC: inject ObjectMapper@437e951d
```

> *With `@Configuration` and `@Bean`, the object is created only once. Next time Spring reuses the existing one, so `logger.info` won't run again.* (notes)

### Facts to remember
- **Bean name = method name**. Here it's `"getMapper"`, not `"objectMapper"`. A better name for the method would be `objectMapper()`, or you can write `@Bean("objectMapper")`.
- The default scope is **singleton**. Change it with `@Scope("prototype")` on the method.
- `@Bean` method **parameters are injected** too. The class code has this commented out:
  ```java
  public ObjectMapper getMapper(@Value("${my-app.count.value}") Integer count) { ... }
  ```
- Spring Boot **already** creates an `ObjectMapper` for you (auto-configuration). When you define your own `@Bean`, Boot **backs off** and uses yours.

---

## 3. Why `@Configuration` and not `@Component`?

Both make `DemoConfiguration` a bean. The difference shows up when someone **calls the `@Bean` method directly**, like `demoConfiguration.getMapper()`:

```mermaid
flowchart TB
    CALL["demoController calls<br/>demoConfiguration.getMapper()"]
    CALL --> Q{"Class annotation?"}
    Q -- "@Configuration" --> PX["Goes through the PROXY<br/>proxy asks the container"]
    PX --> SC{"Scope of the<br/>getMapper bean?"}
    SC -- singleton --> SAME["Returns the SAME<br/>ObjectMapper every time"]
    SC -- prototype --> NEWP["Container creates<br/>a NEW one each time"]
    Q -- "@Component" --> PLAIN["Plain Java method call<br/>no proxy"]
    PLAIN --> NEWC["new ObjectMapper()<br/>EVERY call, even if 'singleton'"]
```

Try it: print `demoConfiguration.getClass()` and you'll see something like
`DemoConfiguration$$EnhancerBySpringCGLIB$$a1b2c3`. That's the proxy.

---

## 4. The four scope combinations (from `DemoConfiguration.java`)

The instructor tested every combination of **class scope** × **`@Bean` method scope**, in two situations:
- **(a)** `DemoController` calls `demoConfiguration.getMapper()` on every API call
- **(b)** `DemoController` has `@Autowired ObjectMapper` directly

| `DemoConfiguration` scope | `getMapper()` scope | (a) call via config | (b) `@Autowired ObjectMapper` |
|---|---|---|---|
| Singleton | Singleton | **same** object every call | 1 instance |
| Singleton | Prototype | **different** object every call | 1 instance |
| Prototype | Singleton | **same** object every call | 1 instance |
| Prototype | Prototype | **different** object every call | 1 instance |

### The two rules hidden in this table

```mermaid
flowchart LR
    R1["Rule 1:<br/>Only the scope on the @Bean METHOD<br/>decides what a call returns.<br/>The class scope does not matter."]
    R2["Rule 2:<br/>Autowiring happens ONCE,<br/>when the singleton controller is created.<br/>So column (b) is always 1 instance."]
```

1. **The method-level scope matters, not the class-level scope.** The proxy always asks the container, and the container follows the `@Bean` method's scope.
2. **Autowiring happens at class (object creation) level, not per function call.** `DemoController` is a singleton, so it gets its `ObjectMapper` once and keeps it, even if `getMapper` is prototype. (This is the same gotcha as [14 — prototype inside a singleton](14-bean-scopes.md).)

---

## 🗣️ How to explain it (if someone asks)

> **"What is `@Bean`, and when do you use it instead of `@Component`?"**
>
> "`@Component` goes on **my own classes**. When I need a bean of a class I **can't annotate**, such as a **library class** like `ObjectMapper` or `RestTemplate`, or when the object needs custom setup, I write a method annotated with `@Bean` inside a `@Configuration` class and return the object from it. Spring calls the method once (for a singleton), stores the result as a bean, and I can `@Autowired` it anywhere. The bean's name is the **method name**."

**Likely follow-ups:**
- **"Why `@Configuration` and not `@Component` for `@Bean` methods?"** A `@Configuration` class is wrapped in a **CGLIB proxy**, so calling a `@Bean` method returns the **container's bean** and respects its scope. In a plain `@Component`, calling the method just runs it and creates a **new object every time**.
- **"If the config class is prototype and the `@Bean` method is singleton, which one wins?"** The scope on the **`@Bean` method** decides what the method returns.
- **"Spring Boot already has an `ObjectMapper`. What happens if I define one?"** Boot's auto-configuration **backs off** and uses yours.

---

## ✅ Key takeaways
- Use `@Bean` methods inside a `@Configuration` class to make beans of **library classes**.
- The bean name is the **method name**. The default scope is singleton.
- `@Configuration` adds a **proxy**, so calling a `@Bean` method returns the container's bean. With `@Component` you'd just get a plain `new` each time.
- The scope on the **`@Bean` method** decides the behaviour. Autowiring into a singleton happens **once**.

[⬅ Previous](14-bean-scopes.md) | [Index](00-README.md) | [Next: Cheat Sheet ➡](16-cheat-sheet-and-quiz.md)
