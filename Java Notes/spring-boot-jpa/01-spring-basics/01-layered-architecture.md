# Layered Architecture (Controller → Service → Repository)

> **Class:** L21 · **Section:** 01-spring-basics · [⬅ Prev](../README.md) · [🏠 Index](../README.md) · [Next ➡](02-beans-and-stereotype-annotations.md)

## 📖 Definition
> **Layered architecture** splits a backend application into layers, and each layer has one job. A request moves down through the layers to the database, and the result moves back up the same way.

| Term | Definition |
|---|---|
| **Client** | Whoever calls your API: Postman, a browser, a mobile app, another service. |
| **DispatcherServlet** | Spring's "front desk". It receives every HTTP request and sends it to the right controller method. |
| **Controller** | Handles HTTP. It reads the URL, the parameters and the body, calls the service, and returns the response. |
| **Service** | Holds the **business logic** (rules, checks, calculations). |
| **Repository / DAO** | **D**ata **A**ccess **O**bject. The only layer that talks to the database. |
| **@RestController** | Marks a class as a controller whose return values are written straight to the HTTP response as JSON. |
| **@RequestBody** | Converts the JSON request body into a Java object. |
| **@ResponseBody** | Converts a Java return value into JSON. `@RestController` already includes it. |
| **@PathVariable** | Reads a value from inside the URL path, like `/employees/{employeeId}`. |
| **@RequestParam** | Reads a value from the query string, like `/employees?id=5`. |

## 🧒 Explain Like I'm New
Think of a **restaurant**:

- **You (client)** place an order.
- The **receptionist (DispatcherServlet)** sends you to the right table.
- The **waiter (Controller)** takes your order. They don't cook.
- The **chef (Service)** decides how to make the dish: the rules and the recipe.
- The **store-room keeper (Repository)** is the only person allowed to take ingredients from the **store room (Database)**.

Everyone does **one** job. If the store room moves to a new building (for example, MySQL is replaced by PostgreSQL), only the store-room keeper has to change. The waiter and the chef don't notice.

The class wrote it as a chain of dependencies:
```
EmployeeController --(has a dependency on)--> EmployeeService
EmployeeService    --(has a dependency on)--> EmployeeRepository
```

## 🗺️ Diagram

```mermaid
flowchart LR
    C["Client (Postman)"] --> DS[DispatcherServlet]
    DS --> CT[EmployeeController]
    CT --> SV[EmployeeService]
    SV --> RP["EmployeeRepository (DAO)"]
    RP --> DB[(MySQL)]
    DB -. result .-> RP
    RP -. Employee .-> SV
    SV -. Employee .-> CT
    CT -. JSON .-> C
```

What happens for `POST /employees`:

```mermaid
sequenceDiagram
    participant Client
    participant DS as DispatcherServlet
    participant Ctrl as EmployeeController
    participant Svc as EmployeeService
    participant Repo as EmployeeRepository
    participant DB as MySQL
    Client->>DS: POST /employees with JSON body
    DS->>Ctrl: createEmployee(employee)
    Note over Ctrl: @RequestBody turns JSON into an Employee object
    Ctrl->>Svc: createEmployee(employee)
    Svc->>Repo: createEmployee(employee)
    Repo->>DB: INSERT INTO employees ...
    DB-->>Repo: OK
    Repo-->>Svc: done
    Svc-->>Ctrl: done
    Ctrl-->>Client: 200 OK
```

## 💻 Example
```java
@RestController                       // controller + @ResponseBody (Java -> JSON)
public class EmployeeController {

    @Autowired
    EmployeeService employeeService;  // Controller depends on Service

    // POST /employees   body: {"id":1,"name":"Piyush","age":25,...}
    @PostMapping("/employees")
    public void createEmployee(@RequestBody Employee employee) {   // JSON -> Java
        employeeService.createEmployee(employee);
    }

    // GET /employees/5   -> 5 comes from the PATH
    @GetMapping("/employees/{employeeId}")
    public Employee getEmployee(@PathVariable("employeeId") Integer id) {
        return employeeService.getEmployee(id);   // returned object -> JSON
    }

    // DELETE /employees?id=5   -> 5 comes from the QUERY STRING
    @DeleteMapping("/employees")
    public Employee deleteEmployee(@RequestParam("id") Integer employeeId) {
        return employeeService.deleteEmployee(employeeId);
    }
}

@Service
public class EmployeeService {
    @Autowired
    EmployeeRepository employeeRepository;   // Service depends on Repository

    public void createEmployee(Employee e) {
        // business rules would go here (e.g. age must be >= 18)
        employeeRepository.createEmployee(e);
    }
}
```

**@PathVariable vs @RequestParam:**

| | URL example | Usually used for |
|---|---|---|
| `@PathVariable` | `/employees/5` | Identifying **one specific resource** |
| `@RequestParam` | `/employees/age?age=30` | **Filters / options** (search, sort, page) |

## ⚠️ Common Mistakes & Gotchas
- **Putting SQL in the controller.** That skips the layers. Database code belongs only in the repository.
- **Putting business rules in the repository.** The repository should only read and write data.
- **Using `@Controller` instead of `@RestController`** for a JSON API. Without `@ResponseBody`, Spring thinks you are returning the name of an HTML view.
- **A name in `@PathVariable("employeeId")` that doesn't match `{employeeId}`** in the URL → error.
- **Making a missing `@RequestParam` optional:** by default the parameter is required. Use `required = false` or `defaultValue` to make it optional.

## 📝 From Your Notes (clarified)
Your notes don't cover this flow directly, but your class code has this comment:
`Client --> (Dispatcher servlet) --> Controller --> Service --> Repository / DAO --> Underlying DB`
✅ That is exactly right. Remember **DispatcherServlet** as the single entry point: every HTTP request in Spring MVC passes through it first.

## ✅ Quick Recap
- Each layer has one job: **Controller = HTTP**, **Service = business logic**, **Repository = database**.
- Requests go **down** the layers; responses come back **up**.
- `@RequestBody` converts JSON → Java. `@ResponseBody` (built into `@RestController`) converts Java → JSON.
- `@PathVariable` reads `/employees/5`. `@RequestParam` reads `?id=5`.
- Layers make the code easier to change, test and read.

## 🧠 Check Yourself
1. Which layer should contain `INSERT INTO employees ...`?
<details><summary>Answer</summary>The <b>Repository / DAO</b> layer. It is the only layer that talks to the database.</details>

2. For the URL `/employees-by-age?start=20&end=30`, which annotation reads `start`?
<details><summary>Answer</summary><code>@RequestParam("start")</code>, because the value is in the query string after <code>?</code>, not in the path.</details>

3. Why doesn't a method in a `@RestController` need `@ResponseBody`?
<details><summary>Answer</summary><code>@RestController</code> = <code>@Controller</code> + <code>@ResponseBody</code>. Every method's return value is already converted to JSON.</details>
