# 06 — Controllers & Request Handling

[⬅ Previous: Servlets](05-servlets-and-dispatcher-servlet.md) | [Index](00-README.md) | [Next: MVC ➡](07-mvc-architecture.md)

---

## Definitions

> **Controller**: the class where a request **lands first** after the DispatcherServlet. It defines the **API contract** (URL, inputs, outputs) and does basic validation before passing the work on.

> **@Controller**: marks a class as a web controller. **By itself**, the method's return value is treated as the **name of an HTML page (view)** to show.

> **@ResponseBody**: tells Spring *"don't look for an HTML page. Write the return value **directly into the response body**"* (converted to JSON or text).

> **@RestController**: `@Controller` + `@ResponseBody` in one annotation. It's the normal choice for REST APIs.

> **ResponseEntity**: a **class** (not an annotation) that represents the **whole HTTP response**: **status code + headers + body**.

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- *(Intro)* `@RestController`: used to make APIs visible to the dispatcher servlet, so any client can make a request.
- `@RestController`: this annotation makes the class visible to the dispatcher servlet, so it can be added to the **map of prefix → controller class**. The dispatcher servlet then routes requests to that class.
- `@RequestParam`
- `@RequestBody`: converts JSON into Java objects
- `@PathVariable`
- When we send a request body as JSON, the **default constructor** is used to convert it into a Java object. Jackson creates a new object and fills the fields by calling its getters. ⚠️ *(it calls the **setters**. See §3)*
- If we used a parameterised constructor, the JSON may send fields in a different order, which would cause confusion/errors.
- Why do we write `@RestController`? We could use `@Component`, and Spring would still create the object. The reason is that the dispatcher servlet needs the `@RestController` annotation on a class before it treats that class as an **API class**. It looks for specific annotations. Otherwise people could just use `@Component` everywhere.
- **RestController = Controller + ResponseBody**
- `@ResponseEntity`? ⚠️ *(it's a **class**, not an annotation. See §4)* We can use a ResponseEntity and not write `@ResponseBody`, but then every method needs to return a ResponseEntity.

---

## 1. `@RestController = @Controller + @ResponseBody`

The class project's `TestController` uses the long form on purpose, to prove this:

```java
//@RestController
@Controller
@ResponseBody
public class TestController { ... }
```

This behaves **exactly** like `@RestController`. (The reason is in [03 — Annotations](03-annotations-and-reflection.md): `@RestController` carries both annotations on itself.)

```mermaid
flowchart LR
    R["Method returns 'Hello'"] --> Q{"Is @ResponseBody present?<br/>(directly or via @RestController)"}
    Q -- Yes --> J["Write 'Hello' / JSON<br/>into the response body ✅"]
    Q -- No --> V["Treat 'Hello' as a VIEW NAME<br/>look for page hello.html ❌<br/>(error if it doesn't exist)"]
```

### Why not just use `@Component` on controllers?
`@Component` lets Spring **create the object**, but the request-mapping machinery looks specifically for **`@Controller`** to decide *"this class contains API endpoints"*. Each Spring feature looks for **its own specific annotation**, so the right label matters. More in [09 — Beans](09-beans-and-stereotype-annotations.md).

---

## 2. Three ways to receive input

```mermaid
flowchart TB
    URL["POST http://localhost:8080/person/5?notify=true<br/>Body: name = John"]
    URL --> PV["/person/5<br/>@PathVariable<br/>part of the PATH"]
    URL --> RP["?notify=true<br/>@RequestParam<br/>QUERY string after ?"]
    URL --> RB["JSON body<br/>@RequestBody<br/>converted to a Java object"]
```

| Annotation | Reads from | Typical use | Example |
|------------|-----------|-------------|---------|
| `@RequestParam` | Query string `?key=value` | Filters, search, optional values | `/greet?name=John` |
| `@PathVariable` | The URL path itself | Identify **one** resource | `/person/5` |
| `@RequestBody` | Request **body** (JSON) | Send a whole object (create/update) | `{"id":1,"name":"John"}` |

```java
// From TestController: /greet?name=John
@GetMapping("/greet")
public ResponseEntity<String> greet(@RequestParam("name") String name) { ... }

// Path variable example: /person/5
@GetMapping("/person/{id}")
public Person getPerson(@PathVariable("id") int id) { ... }

// From OtherController: JSON body -> Java object
@PostMapping("/person")
public void createPerson(@RequestBody PersonCreateRequest personCreateRequest) { ... }
```

If a required `@RequestParam` is missing, Spring automatically returns **400 Bad Request**.

---

## 3. JSON ⇄ Java object (Jackson)

> **Jackson**: the library (inside `spring-boot-starter-web`) that converts **JSON → Java object** (*deserialization*) and **Java object → JSON** (*serialization*). Its main class is `ObjectMapper`.

### JSON → object (for `@RequestBody`)

```mermaid
sequenceDiagram
    participant J as Jackson
    participant O as PersonCreateRequest object
    Note over J: Incoming JSON is id=1, name=John
    J->>O: new PersonCreateRequest()  (no-arg constructor)
    Note over O: id = 0, name = null (default values)
    J->>O: setId(1)
    J->>O: setName("John")
    Note over O: id = 1, name = John ✅
```

1. Jackson calls the **default (no-arg) constructor** to create an empty object.
2. For every JSON key, it calls the **matching setter** (`"name"` → `setName`).
3. Keys that are missing in the JSON keep their **default values** (`int` → 0, `String` → null, `boolean` → false).

> 📝 **Correction to the notes:** the notes say "use the fields by calling its **getter**". When **reading** JSON, Jackson uses **setters**. It uses **getters** when **writing** an object out as JSON.

**Why the default constructor?** JSON keys can come in **any order**, and by default compiled Java code doesn't keep constructor **parameter names**. So Jackson can't safely guess which key goes into which constructor argument. "Create empty, then set by name" always works.
If there is **no** no-arg constructor, you get:
`Cannot construct instance of 'Person' (no Creators, like default constructor, exist)`.
(Advanced: you *can* use a constructor if you mark it with `@JsonCreator` + `@JsonProperty`.)

### Object → JSON (return value with `@ResponseBody`)
Jackson calls the **getters**: `getId()` → `"id"`, `getName()` → `"name"`, `isSeniorCitizen()` → `"seniorCitizen"`.

```json
{ "id": 5, "name": "John", "seniorCitizen": false }
```
(Notice: the getter `isSeniorCitizen()` becomes the JSON key `seniorCitizen` without the `is`.)

---

## 4. `ResponseEntity`: control the status code and headers

Returning a plain `String` always gives **200 OK**. To choose the status code or add headers, return a `ResponseEntity`.

From `TestController`:
```java
@GetMapping("/greet")
public ResponseEntity<String> greet(@RequestParam("name") String name) {
    HttpHeaders httpHeaders = new HttpHeaders();
    httpHeaders.add("test-key", "test-value");                 // custom header
    return new ResponseEntity<>("Hello + " + name + "!!!",      // body
                                httpHeaders,                    // headers
                                HttpStatus.CREATED);            // 201
}
```

Shorter "builder" style that does the same thing:
```java
return ResponseEntity.status(HttpStatus.CREATED)
                     .header("test-key", "test-value")
                     .body("Hello + " + name + "!!!");
```

```mermaid
flowchart LR
    RE["ResponseEntity"] --> S["Status code<br/>201 CREATED"]
    RE --> H["Headers<br/>test-key: test-value"]
    RE --> B["Body<br/>Hello + John!!!<br/>or a Person as JSON"]
```

### Do I need `@ResponseBody` with `ResponseEntity`?
No. Spring recognises the `ResponseEntity` **type** and writes it to the response even without `@ResponseBody`.
**But** then **every** method in that `@Controller` must return `ResponseEntity`. Otherwise a method returning a plain `String` would be treated as a view name again. So it's simpler to keep `@RestController` and use `ResponseEntity` wherever you need a custom status.

---

## 🗣️ How to explain it (if someone asks)

> **"What's the difference between `@Controller` and `@RestController`?"**
>
> "`@Controller` marks a web controller whose return values are treated as **view names**, which is used for server-rendered HTML pages. `@RestController` is **`@Controller` + `@ResponseBody`**, so whatever the method returns is written **directly into the response body**, usually as JSON. For REST APIs I use `@RestController`."

> **"`@RequestParam` vs `@PathVariable` vs `@RequestBody`?"**
>
> "`@PathVariable` reads part of the **URL path**, like the `5` in `/person/5`. It's used to identify one resource. `@RequestParam` reads **query parameters** after the `?`, typically for filters or options. `@RequestBody` takes the **JSON body** and converts it into a Java object using Jackson. It's used for create and update requests."

**Likely follow-ups:**
- **"What is `ResponseEntity`?"** A class that represents the **full HTTP response**: status code, headers and body. I return it when I need something other than 200, like **201 Created**, or need custom headers.
- **"Why does the request class need a no-arg constructor?"** Jackson creates an empty object with the no-arg constructor, then calls the **setter** for each JSON key. Missing keys keep their default values.
- **"Why not put `@Component` on a controller?"** The bean would be created, but the URL mappings are only registered for classes marked `@Controller`. So the endpoints would return 404.

---

## ✅ Key takeaways
- `@RestController` = `@Controller` + `@ResponseBody`. Without `@ResponseBody`, return values are treated as page names.
- `@RequestParam` = `?query`, `@PathVariable` = `/path/{x}`, `@RequestBody` = JSON body.
- Jackson: **no-arg constructor + setters** for JSON → object, **getters** for object → JSON.
- `ResponseEntity` = status + headers + body. It is a class you return, not an annotation.

[⬅ Previous](05-servlets-and-dispatcher-servlet.md) | [Index](00-README.md) | [Next: MVC ➡](07-mvc-architecture.md)
