# Spring Boot — Beginner Notes (Index)

These notes explain the Spring Boot concepts from the lectures **"Spring Boot Intro"**, **"Spring Boot 2"** and **L19–L20 Spring Beans**.
Each concept has its **own small file**. Read them in order, because each one builds on the one before it.

> **How to read the diagrams:** the diagrams are written in **Mermaid**. GitHub and GitLab show them automatically.
> In VS Code, install the extension **"Markdown Preview Mermaid Support"** and open the preview (`Ctrl+Shift+V`).

---

## Learning path

| # | Topic | What you will learn |
|---|-------|---------------------|
| 01 | [Spring Boot & Embedded Servers](01-spring-boot-and-embedded-servers.md) | What Spring Boot is, Tomcat/Jetty/Undertow, Java version rules |
| 02 | [application.properties & YAML](02-application-properties-and-yaml.md) | Where configuration lives, `@ConfigurationProperties` |
| 03 | [Annotations & Reflection](03-annotations-and-reflection.md) | What `@Something` really is, `@Target`, `@Retention`, how Spring reads annotations |
| 04 | [HTTP Methods & Status Codes](04-http-methods-and-status-codes.md) | GET/POST/PUT/PATCH, upsert, 2xx/4xx/5xx |
| 05 | [Servlets & DispatcherServlet](05-servlets-and-dispatcher-servlet.md) | How a request travels from the client to your method and back, threads |
| 06 | [Controllers & Request Handling](06-controllers-and-request-handling.md) | `@RestController`, `@RequestParam`, `@PathVariable`, `@RequestBody`, `ResponseEntity` |
| 07 | [MVC Architecture](07-mvc-architecture.md) | Model, View, Controller |
| 08 | [Inversion of Control (IoC)](08-inversion-of-control.md) | The 1st pillar of Spring. The IoC container and `ApplicationContext` |
| 09 | [Beans & Stereotype Annotations](09-beans-and-stereotype-annotations.md) | What a bean is, `@Component`, `@Service`, `@Controller`... |
| 10 | [Component Scanning](10-component-scanning.md) | How Spring finds your classes, `@ComponentScan` |
| 11 | [Dependency Injection (DI)](11-dependency-injection.md) | The 2nd pillar of Spring. `@Autowired`, why not `new` or `static` |
| 12 | [Types of Dependency Injection](12-types-of-dependency-injection.md) | Field, constructor and setter injection, plus common mistakes |
| 13 | [@Value — Injecting Properties](13-value-annotation.md) | Reading `application.properties` values into code |
| 14 | [Bean Scopes](14-bean-scopes.md) | Singleton vs prototype, thread safety |
| 15 | [@Configuration & @Bean](15-configuration-and-bean.md) | Making beans of library classes (for example `ObjectMapper`) |
| 16 | [Cheat Sheet, Quiz & Note Corrections](16-cheat-sheet-and-quiz.md) | Quick revision before an interview |

---

## The big picture in one diagram

The rest of the notes explain every box in this diagram.

```mermaid
flowchart TB
    subgraph STARTUP["1 - Application startup (main thread)"]
        A["main() calls SpringApplication.run()"] --> B["Component scan:<br/>find classes with @Component"]
        B --> C["IoC: create objects (beans)"]
        C --> D["DI: connect beans to each other<br/>(@Autowired)"]
        D --> E["Store all beans in the<br/>IoC Container / ApplicationContext"]
        E --> F["Start embedded Tomcat on port 8080"]
    end

    subgraph REQUEST["2 - Each API call (worker thread)"]
        G["Client sends HTTP request"] --> H["Tomcat"]
        H --> I["DispatcherServlet"]
        I --> J["Your @RestController method"]
        J --> K["Your @Service bean"]
        K --> J
        J --> L["Return value converted to JSON"]
        L --> M["HTTP response sent to client"]
    end

    STARTUP --> REQUEST
```

## The two pillars of Spring (from the instructor's notes)

```mermaid
flowchart LR
    S["Spring Boot"] --> IOC["Pillar 1:<br/>Inversion of Control<br/>Spring CREATES the objects"]
    S --> DI["Pillar 2:<br/>Dependency Injection<br/>Spring CONNECTS the objects"]
    IOC --> BEAN["The created objects are called BEANS"]
    DI --> BEAN
```

> **One-line summary:** *IoC = Spring makes your objects. DI = Spring hands those objects to the classes that need them.*

---

## 🗣️ How to explain Spring Boot in one minute (if someone asks)

**Tip for any concept:** give a **one-line definition**, then a **small example**, then **why it's useful**. Each concept page ends with a ready-made answer in this style.

> **"Explain Spring Boot / Spring Core to me."**
>
> "Spring is built on two ideas. **Inversion of Control**: instead of my code creating objects with `new`, Spring creates them at startup and keeps them in its **IoC container**. These objects are called **beans**, and I mark them with annotations like `@Service` or `@RestController`. **Dependency Injection**: Spring then hands those beans to the classes that need them, preferably through the constructor. **Spring Boot** adds auto-configuration and an embedded Tomcat, so a REST API is just a `@RestController` class plus `java -jar`. When a request arrives, Tomcat passes it to the **DispatcherServlet**, which routes it to my controller method, and Jackson turns the return value into JSON."

---

### Source material
- Class code: `JBDL-82-master/L19-L20_Spring-Beans` (package `com.example.demo_beans`)
- Personal notes: *Spring boot intro.pdf*, *Spring boot 2.pdf*
