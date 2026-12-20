# 05 — Servlets, DispatcherServlet & Request Threads

[⬅ Previous: HTTP Methods](04-http-methods-and-status-codes.md) | [Index](00-README.md) | [Next: Controllers ➡](06-controllers-and-request-handling.md)

---

## Definitions

> **Servlet**: a Java class that runs **inside a web server**, receives an HTTP request and produces an HTTP response. It acts as a **listener/watcher** for requests arriving on a port.

> **Servlet container**: the web server (Tomcat, Jetty, Undertow) that **listens on the port**, turns raw network bytes into Java objects (`HttpServletRequest` / `HttpServletResponse`) and **calls the servlet**.

> **DispatcherServlet**: Spring's **one main servlet**, the "**main gate**" (front controller). **Every** request passes through it, and it **dispatches** (routes) each one to the correct controller method.

> **Handler mapping**: the "address book" that says *which controller method handles which URL + HTTP method*. In Spring this is `RequestMappingHandlerMapping`.

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- The Spring Boot code starts running in the **main thread**. When a request comes, it runs in a new thread. The thread name depends on the server. ⚠️ *(a thread taken from a **pool**. See §4)*
- **HTTP servlet?** It's like an interceptor. When a client sends a request, it goes to the server. It's like a **main gate that everyone has to pass** (this main gate is the HTTP servlet). It transforms the incoming requests into an understandable format (the `HttpServlet` class) and passes them to a different class, e.g. a controller.
- It intercepts all the requests, converts them into Java classes, and passes them to the controller.
- A servlet is a Java class which acts like a **listener/watcher** that listens for incoming requests on a particular port.
- `DispatcherServlet → FrameworkServlet → HttpServletBean → HttpServlet → GenericServlet → Servlet`
- **Steps: how a request is received by the server and leaves the server:**
  Client → **DispatcherServlet** (intercepts any incoming HTTP request on port 8080) → **RequestMappingHandlerMapping** (decides which Java class to route this request to) → the respective **controller's function** (the function the user created for the given endpoint) → the function executes (the user's logic runs) → **RequestResponseBodyMethodProcessor** (the response returned by the user's function goes back to the client through this class)
- The servlet engine is initialised/created when the application starts for the first time. On later API calls, a new thread is registered on the servlet to handle each call, and it is destroyed after the response is written back to the socket. ⚠️ *(threads are **re-used**, and the DispatcherServlet initialises on the **first request**. See §4)*

---

## 1. The office receptionist analogy

```mermaid
flowchart LR
    V["Visitor<br/>(client / Postman / browser)"] --> G["Building gate + security<br/>(Tomcat on port 8080)"]
    G --> R["Receptionist<br/>(DispatcherServlet)"]
    R -- "checks the directory<br/>(HandlerMapping)" --> D1["Room: TestController.greet()"]
    R --> D2["Room: OtherController.greet2()"]
    R --> D3["Room: DemoController.getObjectMapper()"]
```

- Visitors don't walk into random rooms. **Everyone** goes to the receptionist first.
- The receptionist looks up the **directory** (handler mapping) and sends the visitor to the right room (controller method).
- The receptionist also takes the reply back to the visitor.

---

## 2. The servlet family tree

The notes listed this chain: `DispatcherServlet → FrameworkServlet → HttpServletBean → HttpServlet → GenericServlet → Servlet`

```mermaid
classDiagram
    class Servlet {
        <<interface>>
        service(request, response)
    }
    class GenericServlet {
        <<abstract>>
    }
    class HttpServlet {
        doGet()
        doPost()
        doPut()
        doDelete()
    }
    class HttpServletBean
    class FrameworkServlet
    class DispatcherServlet {
        doDispatch()
    }
    Servlet <|.. GenericServlet : implements
    GenericServlet <|-- HttpServlet : extends
    HttpServlet <|-- HttpServletBean : extends
    HttpServletBean <|-- FrameworkServlet : extends
    FrameworkServlet <|-- DispatcherServlet : extends
```

- `Servlet`, `GenericServlet`, `HttpServlet` come from the **Java Servlet API** (`javax.servlet` in Boot 2, `jakarta.servlet` in Boot 3).
- `HttpServletBean`, `FrameworkServlet`, `DispatcherServlet` are **Spring's** classes built on top.

---

## 3. The journey of one request (step by step)

Example: `GET http://localhost:8080/greet?name=John`

```mermaid
sequenceDiagram
    autonumber
    participant Client
    participant Tomcat as Tomcat (port 8080)
    participant DS as DispatcherServlet
    participant HM as RequestMappingHandlerMapping
    participant HA as RequestMappingHandlerAdapter
    participant C as TestController.greet()
    participant MP as Return value processor + Jackson

    Client->>Tomcat: GET /greet?name=John
    Tomcat->>DS: HttpServletRequest (on a worker thread)
    DS->>HM: Who handles GET /greet ?
    HM-->>DS: TestController.greet(String name)
    DS->>HA: Please call it
    HA->>HA: Read ?name=John for @RequestParam
    HA->>C: greet("John")
    C-->>HA: ResponseEntity("Hello + John!!!", 201)
    HA->>MP: Convert the return value
    MP-->>Tomcat: Write status, headers, body bytes
    Tomcat-->>Client: HTTP 201 + "Hello + John!!!"
```

The same steps in words (matching the notes):
1. **Client** sends a request.
2. **DispatcherServlet** intercepts **every** HTTP request coming to port 8080.
3. **RequestMappingHandlerMapping** decides **which Java class and method** gets this request.
4. *(Bonus step not in the notes:)* **RequestMappingHandlerAdapter** prepares the method's arguments (`@RequestParam`, `@RequestBody`...) and calls the method.
5. **Your controller function runs** your logic.
6. The return value is converted and sent back. For a plain object with `@ResponseBody` this is done by **`RequestResponseBodyMethodProcessor`** (it uses Jackson to make JSON). For a `ResponseEntity` return value, its sibling `HttpEntityMethodProcessor` does the same job.

### When is the "address book" built?
At **startup**, not on every request:

```mermaid
flowchart LR
    subgraph START["At startup, once"]
        A["Find all @Controller beans"] --> B["Reflection: read @GetMapping,<br/>@PostMapping on each method"]
        B --> C["Build map:<br/>GET /greet -> TestController.greet<br/>GET /greet2 -> OtherController.greet2<br/>POST /person -> OtherController.createPerson"]
    end
    subgraph EACH["On every request"]
        D["GET /greet2 arrives"] --> E["Look it up in the map"] --> F["Call OtherController.greet2"]
    end
    C --> E
```

With `logging.level.root=debug` (as in the class project) you can see these mappings printed in the startup logs.

---

## 4. Threads: who runs my code?

> **Thread**: a single line of execution inside a program. Many threads can run at the same time.

- **Main thread**: runs `main()` → `SpringApplication.run()`. It creates all beans and starts Tomcat.
- **Worker threads**: Tomcat keeps a **thread pool** (by default up to 200 threads). **Each incoming request is handled by one worker thread** from the pool.
- The **thread name depends on the server**: Tomcat uses `http-nio-8080-exec-1`, Jetty `qtp...-23`, Undertow `XNIO-1 task-1`.

```mermaid
flowchart TB
    M["main thread<br/>creates beans, starts Tomcat"] --> P["Tomcat thread pool"]
    P --> T1["http-nio-8080-exec-1<br/>handles request A"]
    P --> T2["http-nio-8080-exec-2<br/>handles request B"]
    P --> T3["http-nio-8080-exec-3<br/>handles request C"]
    T1 -- "response written" --> BACK["thread goes BACK to the pool<br/>to serve the next request"]
    T2 --> BACK
    T3 --> BACK
```

> 📝 **Correction to the notes:** the notes say *"a new thread is registered... and is destroyed upon writing the response"*.
> Creating threads is expensive, so Tomcat **re-uses** them. After the response is written, the thread is **returned to the pool**, not destroyed.

> 📝 **About "servlet engine is initialized when the application starts":** Tomcat starts at application startup. But Spring Boot initialises the **DispatcherServlet itself lazily, on the first request**. That's why the log line `Initializing Servlet 'dispatcherServlet'` appears only when you make your **first API call**. You can change this with `spring.mvc.servlet.load-on-startup=1`.

### ⚠️ Why this matters
Many threads call **the same controller object** at the same time (controllers are singletons, see [14 — Bean Scopes](14-bean-scopes.md)).
So **never store per-request data in a field** of a controller or service.

---

## 🗣️ How to explain it (if someone asks)

> **"What happens when a request hits a Spring Boot application?"**
>
> "**Tomcat** accepts the connection on port 8080 and hands the request to a **worker thread** from its pool. That thread passes it to the **DispatcherServlet**, which is Spring's front controller. The DispatcherServlet asks the **HandlerMapping** which controller method matches the URL and HTTP method. That map was built **at startup** by scanning the `@Controller` classes with reflection. A **HandlerAdapter** resolves the arguments, like `@RequestParam` or `@RequestBody`, and calls my method. The return value is converted to **JSON by Jackson** and written to the response. Then the thread goes **back to the pool**."

> **"What is the DispatcherServlet?"**
>
> "It's the **single servlet** in Spring MVC that every request passes through. This is the *front controller* pattern. It contains no business logic. It just **routes** each request to the right controller method and sends the response back."

**Likely follow-ups:**
- **"What is a servlet?"** A Java class that runs inside a web server (servlet container) such as Tomcat and handles HTTP requests and responses.
- **"Is a controller thread-safe?"** The controller is a **singleton shared by all request threads**, so it's safe only if it's **stateless**, meaning there's no per-request data in its fields.
- **"Are threads created per request?"** No. Tomcat keeps a thread pool (200 threads by default) and re-uses them.

---

## ✅ Key takeaways
- A **servlet** handles HTTP requests. **Tomcat** is the container that runs servlets.
- **DispatcherServlet** is Spring's single front door. All requests go through it.
- The URL → method map is built **once at startup** using reflection.
- Each request runs on a **worker thread from a pool**, and the thread is re-used afterwards.

[⬅ Previous](04-http-methods-and-status-codes.md) | [Index](00-README.md) | [Next: Controllers ➡](06-controllers-and-request-handling.md)
