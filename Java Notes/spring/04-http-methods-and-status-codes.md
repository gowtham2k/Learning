# 04 — HTTP Methods & Status Codes

[⬅ Previous: Annotations](03-annotations-and-reflection.md) | [Index](00-README.md) | [Next: Servlets ➡](05-servlets-and-dispatcher-servlet.md)

---

## Definitions

> **HTTP method (verb)**: the word at the start of a request that tells the server **what action** you want: read, create, replace, modify or delete.

> **Status code**: a **3-digit number** the server sends back to say **how the request went**. The first digit tells you the category.

> **Upsert**: **up**date + in**sert**. *"If the record exists, update it. Otherwise insert it."*

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- GET
- POST
- PUT: complete update
- PATCH: get the old data, update the fields that are needed, merge the two. Partial update.
- If we define a method in the controller, all methods will work. It's generic, and we can hit it using GET, POST, PUT. *(true for `@RequestMapping` **without** a `method`. See §2)*
- Upsert = update if present, or insert. In scenarios like this we can add two methods.
- Status codes:
  - **2xx**: the server code executed correctly, there is no bug or error. 200 OK, 201 Created, 204 No Content
  - **3xx**: redirections
  - **4xx**: client errors. 400 Bad Request, 401 Unauthenticated, 402 -, 403 -, 404 - *(filled in, in §3)*
  - **5xx**

---

## 1. HTTP methods

| Method | Meaning | Real-life example | Spring annotation |
|--------|---------|-------------------|-------------------|
| **GET** | Read data. Changes nothing | View your profile | `@GetMapping` |
| **POST** | Create something new | Sign up a new user | `@PostMapping` |
| **PUT** | **Replace the whole** record | Re-fill the entire form | `@PutMapping` |
| **PATCH** | **Change only some fields** | Change only your phone number | `@PatchMapping` |
| **DELETE** | Remove | Delete your account | `@DeleteMapping` |

### PUT vs PATCH: the difference that confuses everyone

Existing record: `{ "id": 1, "name": "John", "city": "Pune" }`

```mermaid
flowchart TB
    OLD["Stored record<br/>id=1, name=John, city=Pune"]

    OLD --> PUT["PUT /person/1<br/>body: name=Johnny"]
    PUT --> R1["Result: id=1, name=Johnny, city=null<br/>❗ whole record REPLACED,<br/>missing field becomes empty"]

    OLD --> PATCH["PATCH /person/1<br/>body: name=Johnny"]
    PATCH --> R2["Result: id=1, name=Johnny, city=Pune<br/>✅ old data + new fields MERGED"]
```

- **PUT** = complete update (send everything).
- **PATCH** = partial update: *get the old data → change only the given fields → merge → save*.

### Upsert
```mermaid
flowchart LR
    REQ["Save person id=7"] --> Q{"Does id=7<br/>exist?"}
    Q -- Yes --> U["UPDATE it"]
    Q -- No --> I["INSERT it"]
```
You can do this in one endpoint (usually `PUT`), or keep two separate methods (`POST` to create, `PUT`/`PATCH` to update), as mentioned in the notes.

---

## 2. "If we just define a method, all HTTP methods work"

That happens when you use the **generic** `@RequestMapping` **without** saying which method:

```java
@RequestMapping("/hello")        // GET, POST, PUT, DELETE... ALL reach this method
public String hello() { return "hi"; }

@GetMapping("/hello2")           // ONLY GET reaches this method
public String hello2() { return "hi"; }
// @GetMapping("/x") is a shortcut for @RequestMapping(value = "/x", method = RequestMethod.GET)
```

Calling `POST /hello2` gives **405 Method Not Allowed**.

---

## 3. Status codes

```mermaid
flowchart LR
    S["Status code"] --> A["1xx<br/>Info<br/>(rarely seen)"]
    S --> B["2xx ✅<br/>Success"]
    S --> C["3xx ↪️<br/>Redirect<br/>go somewhere else"]
    S --> D["4xx 🙋<br/>CLIENT made<br/>a mistake"]
    S --> E["5xx 💥<br/>SERVER has<br/>a problem"]
```

| Code | Name | Meaning in simple words |
|------|------|-------------------------|
| **200** | OK | Worked, here is your data |
| **201** | Created | Worked, and something new was created (used in `TestController.greet`) |
| **202** | Accepted | Received, will be processed (used in `TestController.getDetails`) |
| **204** | No Content | Worked, but there is nothing to send back |
| 301 / 302 | Moved | The resource lives at another URL |
| 304 | Not Modified | Use your cached copy |
| **400** | Bad Request | Your request is wrong (for example a required `?name=` is missing) |
| **401** | Unauthorized | **Who are you?** You are not logged in, i.e. *unauthenticated* |
| 402 | Payment Required | Reserved, rarely used |
| **403** | Forbidden | **I know who you are, but you are not allowed** |
| **404** | Not Found | No such URL or resource |
| 405 | Method Not Allowed | Right URL, wrong HTTP method |
| 409 | Conflict | Clashes with current data (for example a duplicate) |
| **500** | Internal Server Error | Bug or exception in the server code |
| 502 | Bad Gateway | A server in the middle got a bad reply |
| 503 | Service Unavailable | Server is down or overloaded |
| 504 | Gateway Timeout | A server in the middle waited too long |

### 401 vs 403 (office building analogy)
```mermaid
flowchart LR
    P["Person at office"] --> G{"Has an ID card?"}
    G -- No --> E401["401 Unauthorized<br/>security guard: show your ID"]
    G -- Yes --> R{"Allowed in<br/>the server room?"}
    R -- No --> E403["403 Forbidden<br/>ID is valid but no access"]
    R -- Yes --> OK["200 OK, come in"]
```

### Which code does Spring send by default?
| Situation | Code |
|-----------|------|
| Your method returns normally | **200** |
| No controller method matches the URL | **404** |
| Required `@RequestParam` is missing, or the JSON is invalid | **400** |
| URL matches but the HTTP method doesn't | **405** |
| Your code throws an exception that isn't handled | **500** |

To send a **different** code (201, 202...), return a `ResponseEntity`. See [06 — Controllers](06-controllers-and-request-handling.md).

---

## 🗣️ How to explain it (if someone asks)

> **"What's the difference between PUT and PATCH?"**
>
> "**PUT replaces** the whole resource. I send the complete object, and any field I leave out becomes empty. **PATCH is a partial update**. I send only the fields I want to change, and the server merges them into the existing record. For example, to change only a user's phone number, PATCH is the right choice."

> **"Explain the HTTP status code families."**
>
> "The first digit tells the category. **2xx** is success (200 OK, 201 Created, 204 No Content). **3xx** is a redirect. **4xx** means the **client** did something wrong: 400 bad input, 401 not logged in, 403 logged in but not allowed, 404 not found. **5xx** means the **server** failed, for example 500 when an unhandled exception occurs."

**Likely follow-ups:**
- **"401 vs 403?"** 401 = *who are you?* (not authenticated). 403 = *I know who you are, but you can't do this* (not authorised).
- **"What is upsert?"** Update if the record exists, insert if it doesn't.
- **Bonus: "What does idempotent mean?"** Calling it many times has the **same effect** as calling it once. GET, PUT and DELETE are idempotent. POST is not, because each call can create a new record.

---

## ✅ Key takeaways
- GET reads, POST creates, PUT **replaces**, PATCH **partially updates**, DELETE removes.
- `@RequestMapping` without a method accepts **all** HTTP methods.
- 2xx = success, 4xx = the client's fault, 5xx = the server's fault.
- 401 = not logged in. 403 = logged in but not allowed.

[⬅ Previous](03-annotations-and-reflection.md) | [Index](00-README.md) | [Next: Servlets ➡](05-servlets-and-dispatcher-servlet.md)
