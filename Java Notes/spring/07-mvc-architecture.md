# 07 — MVC Architecture

[⬅ Previous: Controllers](06-controllers-and-request-handling.md) | [Index](00-README.md) | [Next: Inversion of Control ➡](08-inversion-of-control.md)

---

## Definition

> **MVC (Model–View–Controller)**: a way of **organising code into three roles**, so that each part has one clear job:
> - **Model**: the **data** of your application (the "things": User, Order, Product).
> - **View**: **what you send back** to the client (an HTML page, or JSON for REST APIs).
> - **Controller**: the **first landing point** of a request. It defines the API contract, validates the input and passes the work on.

Spring and Spring Boot follow MVC. The web part is literally called **Spring MVC**.

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

> *My PDF notes don't cover MVC. This is from the instructor's `notes.txt`.*

- Spring and Spring Boot follow the **MVC architecture**:
  - **M — Model**: (Amazon Prime: video, user), (Amazon e-commerce: shopping_cart, user, order, product)
  - **V — View**: what data you are returning back to the client from your server
  - **C — Controller**: the first landing point of the network call that the client makes to the server. Here you define the **API contract** and any validations you want to do on the request. Then it can be passed to other classes that implement the **business logic**.

---

## 1. The restaurant analogy

```mermaid
flowchart LR
    C["Customer<br/>(client)"] -- "order" --> W["Waiter<br/>CONTROLLER<br/>takes the order, checks it"]
    W -- "pass the work on" --> K["Kitchen<br/>SERVICE<br/>business logic"]
    K -- "uses" --> I["Ingredients<br/>MODEL<br/>the data"]
    K -- "dish" --> W
    W -- "served plate<br/>VIEW (JSON)" --> C
```

- The **waiter** (controller) doesn't cook. They take the order, check it, and pass it to the kitchen.
- The **kitchen** (service) does the real work.
- The **ingredients and dish** (model) are the data.
- The **plating** (view) is how the result is presented to the customer.

---

## 2. Examples from the notes

| App | Models (data) |
|-----|---------------|
| Amazon Prime | `Video`, `User` |
| Amazon e-commerce | `ShoppingCart`, `User`, `Order`, `Product` |

---

## 3. MVC in the class project

```mermaid
flowchart TB
    CL["Client"] -- "GET /person-details?id=5&name=John" --> TC["TestController<br/>(Controller)"]
    TC -- "testService.createPerson(5, John)" --> TS["TestService<br/>(Service - business logic)"]
    TS -- "new Person()" --> P["Person<br/>(Model)"]
    P --> TS --> TC
    TC -- "ResponseEntity of Person" --> J["JSON id=5, name=John<br/>(View)"]
    J --> CL
```

| Class in the project | MVC role |
|----------------------|----------|
| `TestController`, `OtherController`, `DemoController` | **Controller** |
| `TestService` | **Service** (business logic, called by the controller) |
| `Person` | **Model** (data) |
| `PersonCreateRequest` | **Request model / DTO**: the shape of the incoming JSON |
| JSON returned by Jackson | **View** |

> **DTO (Data Transfer Object)**: a simple class used only to **carry data** in or out of an API (like `PersonCreateRequest`). It's kept separate from the main model, so the API shape and the internal data can change independently.

---

## 4. Where this is going: layered architecture

In upcoming classes (MySQL, JPA, Hibernate) a fourth layer is added:

```mermaid
flowchart LR
    C["@RestController<br/>API layer"] --> S["@Service<br/>business logic"] --> R["@Repository<br/>database access"] --> DB[("MySQL")]
```

**Rule of thumb:** a layer only talks to the layer **next to it**. Controllers don't talk to the database directly.

---

## 🗣️ How to explain it (if someone asks)

> **"What is MVC?"**
>
> "MVC splits an application into **three responsibilities**. The **Model** is the data, like `User`, `Order` or `Product`. The **Controller** is the entry point for a request: it defines the API, validates the input, and **delegates** to a service for the business logic. The **View** is what goes back to the client. In a REST API, that's the **JSON response**. Keeping these separate means each part has one job, so the code is easier to change and test."

**Likely follow-ups:**
- **"How is a typical Spring Boot project layered?"** Controller → Service → Repository → Database. Each layer only talks to the next one.
- **"Should business logic go in the controller?"** No. Controllers stay thin. Logic goes in the `@Service` layer so it can be reused and tested on its own.
- **"What is a DTO?"** A simple class that only carries data in or out of an API (like `PersonCreateRequest`), so the API's shape is separate from the internal model.

---

## ✅ Key takeaways
- **M**odel = data, **V**iew = what is returned (JSON), **C**ontroller = entry point.
- Controllers stay **thin**: validate the request, then delegate to a service.
- Models (`Person`) are created with `new`. Controllers and services are created by Spring (next topic!).

[⬅ Previous](06-controllers-and-request-handling.md) | [Index](00-README.md) | [Next: Inversion of Control ➡](08-inversion-of-control.md)
