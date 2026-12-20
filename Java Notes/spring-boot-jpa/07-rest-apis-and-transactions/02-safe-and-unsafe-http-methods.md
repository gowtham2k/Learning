# Safe vs Unsafe HTTP Methods (and Idempotency)

> **Class:** L26 · **Section:** 07-rest-apis-and-transactions · [⬅ Prev](01-put-vs-patch.md) · [🏠 Index](../README.md) · [Next ➡](03-transactional.md)

## 📖 Definition
> A **safe** HTTP method only *reads*: it does not change data on the server. An **unsafe** method *changes* server state (creates, updates or deletes data).

| Term | Definition |
|---|---|
| **Safe method** | Calling it doesn't modify server data. **GET, HEAD** (also OPTIONS). |
| **Unsafe method** | Calling it may modify server data. **POST, PUT, PATCH, DELETE**. |
| **Idempotent** | Calling it **once or 10 times leaves the server in the same final state**. |
| **CSRF token** | A secret random value the server gives the browser. Unsafe requests must send it back, which proves the request came from your own site and not a malicious one. |
| **Row lock** | While a transaction is changing a row, the DB "locks" it, so other writers to the same row must wait. |

## 🧒 Explain Like I'm New

Think of a **museum**.

- **Safe** = looking at paintings (GET). You can look 100 times and nothing changes.
- **Unsafe** = painting on the canvas (POST/PUT/PATCH/DELETE). The museum is different afterwards.

**Idempotent** is a separate idea: *"If I accidentally do it twice, is it still fine?"*
- Pressing an elevator's "Floor 5" button twice still takes you to floor 5 (**idempotent**).
- Dropping a coin in a donation box twice donates twice (**not idempotent**).

## 🗺️ Diagram

```mermaid
flowchart LR
    subgraph SAFE["Safe - read only"]
        G["GET"] --> SEL["SELECT"]
        H["HEAD"] --> SEL
    end
    subgraph UNSAFE["Unsafe - changes data"]
        P["POST"] --> INS["INSERT"]
        PU["PUT"] --> UPD["UPDATE"]
        PA["PATCH"] --> UPD
        D["DELETE"] --> DEL["DELETE"]
    end
```

## 💻 Example

**Summary table**

| Method | Safe? | Idempotent? | Typical SQL | Class endpoint |
|---|---|---|---|---|
| GET | ✅ | ✅ | `SELECT` (DQL) | `GET /employees/{id}`, `GET /employees/all` |
| HEAD | ✅ | ✅ | `SELECT` (headers only, no body) | — |
| POST | ❌ | ❌ (each call creates a new row) | `INSERT` (DML) | `POST /employees` |
| PUT | ❌ | ✅ (same body twice gives the same row) | `UPDATE` (DML) | `PUT /employees/{id}` |
| PATCH | ❌ | ⚠️ not guaranteed (e.g. "add 1000 to salary") | `UPDATE` (DML) | `PATCH /employees/{id}` |
| DELETE | ❌ | ✅ (deleting twice still means "gone") | `DELETE` (DML) | `DELETE /employees?id=5` |

**Why POST isn't idempotent:**
```http
POST /employees  {"name": "Asha"}   -> row id 8
POST /employees  {"name": "Asha"}   -> row id 9   (a second Asha!)
```

**Sometimes POST is used for *reading*:**
```http
POST /employees/search
{ "departments": ["TECH","HR"], "minSalary": 50000, "ids": [1,2,3, ... 500 ids] }
```
Reasons discussed in class:
- The filter is too big or complex for a URL query string (URLs have length limits).
- Browser or proxy restrictions, or keeping sensitive filters out of URLs and logs.
- Security setups where every call must carry a token in the body.

The trade-off: POST *looks* unsafe, so security filters (like CSRF) and caches treat it more strictly. GET responses can be cached, but POST responses usually aren't.

**Spring Security and CSRF.** By default Spring Security requires a CSRF token on **POST, PUT, PATCH and DELETE** but not on GET/HEAD, because only unsafe methods can harm data.

**Locking.** When two requests update **employee 7** at the same moment, the DB locks that row for the first transaction. The second one **waits** until the first commits. Reads usually don't block like this, which is one reason write-heavy designs are slower.

## ⚠️ Common Mistakes & Gotchas

- **Changing data in a GET handler** (e.g. `GET /employees/delete?id=5`). Browsers, crawlers and prefetchers may call GETs freely, so data could get deleted by accident.
- **Assuming PATCH is idempotent.** "Set age to 31" is idempotent, but "increment salary by 1000" isn't.
- **Retrying POST blindly on timeout** can create duplicate records. Use an idempotency key or check before retrying.
- **Disabling CSRF without understanding why.** It's fine for pure token-based APIs, but risky for browser/cookie-based apps.

## 📝 From Your Notes (clarified)

From the L26 class notes:
> *"POST, PUT, PATCH, DELETE — unsafe methods ⇒ these APIs would be changing the state of the data on the server. GET, HEAD → safe method."* ✅ Correct.

> *"Spring Security: CSRF Token mandatorily for post, put, delete, patch."* ✅ Correct (that's the default behaviour).

The connection to the next topic: the unsafe methods map to **DML** (`INSERT`, `UPDATE`, `DELETE`). In relational databases these run inside **transactions**, so they either fully happen or fully don't.

## ✅ Quick Recap

- Safe = read-only (GET, HEAD). Unsafe = changes data (POST, PUT, PATCH, DELETE).
- Idempotent = repeating the call gives the same end state (GET, PUT, DELETE yes; POST no; PATCH depends).
- GET → SELECT, POST → INSERT, PUT/PATCH → UPDATE, DELETE → DELETE.
- POST is sometimes used for big or complex reads, but it loses caching and needs CSRF.
- Concurrent writes to the same row wait on a lock.

## 🧠 Check Yourself

1. Is `DELETE /employees?id=5` idempotent if the second call returns 404?
<details><summary>Answer</summary>

Yes. Idempotency is about the **server state**, not the response code. After one call or two, employee 5 is gone.
</details>

2. Why does Spring Security skip CSRF checks for GET by default?
<details><summary>Answer</summary>

GET is a safe method and shouldn't change data, so a forged GET can't do harm (as long as you never modify data in GET handlers).
</details>

3. Give one reason to use POST for a search API.
<details><summary>Answer</summary>

The search criteria are too large or complex to fit in the URL (e.g. hundreds of ids or nested filters), or you don't want them to appear in URLs and logs.
</details>
