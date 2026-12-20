# 16 — Cheat Sheet, Quiz & Note Corrections

[⬅ Previous: @Configuration & @Bean](15-configuration-and-bean.md) | [Index](00-README.md)

---

## 1. Annotation cheat sheet

| Annotation | Goes on | What it does | Doc |
|------------|---------|--------------|-----|
| `@SpringBootApplication` | Main class | Starts the app = `@SpringBootConfiguration` + `@EnableAutoConfiguration` + `@ComponentScan` | [01](01-spring-boot-and-embedded-servers.md) |
| `@ConfigurationProperties` | Class | Binds properties with a prefix to fields | [02](02-application-properties-and-yaml.md) |
| `@Target` / `@Retention` / `@Documented` | Annotation | Where it can go / how long it lives / show in Javadoc | [03](03-annotations-and-reflection.md) |
| `@GetMapping` `@PostMapping` `@PutMapping` `@PatchMapping` `@DeleteMapping` | Method | Map a URL + HTTP method | [04](04-http-methods-and-status-codes.md) |
| `@RequestMapping` | Class / method | Generic mapping. Without `method=`, it accepts all HTTP methods | [04](04-http-methods-and-status-codes.md) |
| `@Controller` | Class | Web controller (return value = view name) | [06](06-controllers-and-request-handling.md) |
| `@ResponseBody` | Class / method | Write the return value into the response body (JSON) | [06](06-controllers-and-request-handling.md) |
| `@RestController` | Class | `@Controller` + `@ResponseBody` | [06](06-controllers-and-request-handling.md) |
| `@RequestParam` | Parameter | Read `?key=value` | [06](06-controllers-and-request-handling.md) |
| `@PathVariable` | Parameter | Read `/person/{id}` | [06](06-controllers-and-request-handling.md) |
| `@RequestBody` | Parameter | JSON body → Java object | [06](06-controllers-and-request-handling.md) |
| `@Component` | Class | Make it a bean | [09](09-beans-and-stereotype-annotations.md) |
| `@Service` / `@Repository` | Class | A bean with a role label | [09](09-beans-and-stereotype-annotations.md) |
| `@ComponentScan` | Main/config class | Choose which packages to scan | [10](10-component-scanning.md) |
| `@Autowired` | Field / constructor / setter | Inject a bean | [11](11-dependency-injection.md), [12](12-types-of-dependency-injection.md) |
| `@Value("${key}")` | Field / parameter | Inject a property value | [13](13-value-annotation.md) |
| `@Scope("prototype")` | Class / `@Bean` method | Change the bean scope | [14](14-bean-scopes.md) |
| `@Configuration` | Class | Holds `@Bean` methods (proxied) | [15](15-configuration-and-bean.md) |
| `@Bean` | Method | The returned object becomes a bean | [15](15-configuration-and-bean.md) |

`ResponseEntity` is **not** an annotation. It's a class you return (status + headers + body).

---

## 2. Everything in one diagram

```mermaid
flowchart TB
    subgraph BOOT["Startup"]
        M["@SpringBootApplication main()"] --> SCAN["@ComponentScan<br/>base package + sub-packages"]
        SCAN --> IOC["IoC: create beans<br/>@Component family + @Bean methods"]
        PROPS["application.properties"] --> VAL["@Value / @ConfigurationProperties"]
        VAL --> DI
        IOC --> DI["DI: @Autowired<br/>field / constructor / setter"]
        DI --> CTX["ApplicationContext<br/>(IoC container)"]
    end
    subgraph RUN["Each request"]
        CL["Client"] --> TOM["Tomcat worker thread"]
        TOM --> DS["DispatcherServlet"]
        DS --> HM["HandlerMapping<br/>URL to method"]
        HM --> CTRL["@RestController method<br/>@RequestParam / @PathVariable / @RequestBody"]
        CTRL --> SVC["@Service (singleton bean)"]
        CTRL --> RE["ResponseEntity / object"]
        RE --> JSON["Jackson to JSON"] --> CL
    end
    CTX -.->|"provides beans"| CTRL
```

---

## 3. Self-check quiz

Try to answer each question first, then expand the answer.

<details>
<summary><b>Q1.</b> What's the difference between IoC and DI?</summary>

**IoC** = Spring **creates and manages** the objects (beans). **DI** = Spring **gives** those beans to the classes that need them. IoC creates, DI connects.
</details>

<details>
<summary><b>Q2.</b> <code>@Autowired private static TestService ts;</code> What happens?</summary>

The app **starts**, but `ts` is **null**. Spring ignores `@Autowired` on static fields, so you get a NullPointerException when you use it.
</details>

<details>
<summary><b>Q3.</b> A class has an <code>@Autowired</code> field and you use it inside the constructor. Result?</summary>

**NullPointerException.** Order: field initialisers → constructor → field injection. Use **constructor injection** instead.
</details>

<details>
<summary><b>Q4.</b> Two parameterised constructors, no <code>@Autowired</code>, no no-arg constructor. Result?</summary>

**Application fails to start.** Spring can't choose a constructor ("No default constructor found"). Mark one with `@Autowired`.
</details>

<details>
<summary><b>Q5.</b> A controller is in package <code>my_test_pkg</code>, and the main class is in <code>com.example.demo_beans</code>. Calling its API gives?</summary>

**404.** It's outside the scanned package, so no bean is created. Fix: `@ComponentScan(basePackages = {"com.example.demo_beans", "my_test_pkg"})`.
</details>

<details>
<summary><b>Q6.</b> I put only <code>@Component</code> (not <code>@RestController</code>) on a class with <code>@GetMapping</code> methods. Result?</summary>

The bean **is created**, but its URLs are **not registered**, so you get **404**. URL mapping looks for `@Controller`.
</details>

<details>
<summary><b>Q7.</b> <code>TestService</code> is prototype and injected into the singleton <code>TestController</code>. Do I get a new TestService on each API call?</summary>

**No.** Injection happens once, when the controller is created. Use `ObjectProvider<TestService>.getObject()` to get a new one each time.
</details>

<details>
<summary><b>Q8.</b> Why shouldn't <code>Person</code> be a bean?</summary>

Beans are shared (singleton by default). One shared `Person` would mix up data between users and threads. Models are created with `new`.
</details>

<details>
<summary><b>Q9.</b> PUT vs PATCH?</summary>

PUT **replaces** the whole record (missing fields become empty). PATCH **updates only the given fields** and merges them with the old data.
</details>

<details>
<summary><b>Q10.</b> 401 vs 403?</summary>

401 = **not logged in** (unauthenticated). 403 = **logged in but not allowed** (forbidden).
</details>

<details>
<summary><b>Q11.</b> Why does Jackson need a no-arg constructor for <code>@RequestBody</code>?</summary>

It creates an empty object, then calls the **setters** by JSON key name. JSON keys can come in any order, and constructor parameter names aren't available by default.
</details>

<details>
<summary><b>Q12.</b> <code>@Bean</code> method <code>getMapper()</code> in a <code>@Configuration</code> class. What is the bean's name, and how many times does its log line print?</summary>

The name is **`getMapper`** (the method name). The log prints **once** (singleton). Calls through the `@Configuration` proxy reuse the same bean.
</details>

<details>
<summary><b>Q13.</b> Can Spring Boot 3 run on Java 8?</summary>

**No.** Boot 3 is compiled for Java 17 (class file version 61). Java 8 only understands up to 52, so you get `UnsupportedClassVersionError`.
</details>

<details>
<summary><b>Q14.</b> Are Tomcat worker threads destroyed after each request?</summary>

**No.** They go back to the **thread pool** and are re-used.
</details>

---

## 4. Corrections to the original notes

Small fixes found while making these docs, all explained in the linked pages:

| Notes said | More accurate | Doc |
|------------|---------------|-----|
| Servers are "embedded in the Spring framework itself" | They are separate libraries brought in by **Spring Boot starters** | [01](01-spring-boot-and-embedded-servers.md) |
| Spring Boot 3 works **only** with Java 17 | Java **17 or newer** | [01](01-spring-boot-and-embedded-servers.md) |
| "properties **and xml** file" | properties **and YAML**. Both are loaded, and properties wins on a clash | [02](02-application-properties-and-yaml.md) |
| `@Target`/`@Retention`/`@Documented` are on **every** annotation | Very common but **optional**. Without `@Retention` the default is `CLASS` (invisible at runtime) | [03](03-annotations-and-reflection.md) |
| A new thread is created per request and **destroyed** afterwards | Threads come from a **pool** and are **re-used** | [05](05-servlets-and-dispatcher-servlet.md) |
| Servlet engine initialised at startup | Tomcat starts at startup. The **DispatcherServlet** initialises on the **first request** by default | [05](05-servlets-and-dispatcher-servlet.md) |
| `@ResponseEntity` | `ResponseEntity` is a **class** (return type), not an annotation | [06](06-controllers-and-request-handling.md) |
| JSON → object "by calling its **getter**" | Jackson calls **setters** when reading JSON, and **getters** when writing JSON | [06](06-controllers-and-request-handling.md) |
| `@ResponseBody` "adds a view resolver" (code comment) | It tells Spring to **skip** view resolution and write the value with message converters (Jackson) | [06](06-controllers-and-request-handling.md) |
| `@ComponentScan(basePackages = "that_pkg")` | This **replaces** the default scan, so list your main package too | [10](10-component-scanning.md) |
| `@Value` values must come from `application.properties` | Also env variables, command-line args, etc. | [13](13-value-annotation.md) |

---

## 5. Where to study next
- Official docs: docs.spring.io → *Spring Framework → Core Technologies → The IoC Container*
- baeldung.com → search "Spring Dependency Injection", "Spring Bean Scopes"
- Coming up in class: MySQL, JPA, Hibernate, Redis, Kafka, Spring Security

[⬅ Previous](15-configuration-and-bean.md) | [Index](00-README.md)
