# In-Memory Storage vs Database (The Trade-Off)

> **Class:** L21 · **Section:** 03-jdbc-basics · [⬅ Prev](../02-lombok/02-builder-pattern-and-method-chaining.md) · [🏠 Index](../README.md) · [Next ➡](02-jdbc-connection-and-statements.md)

## 📖 Definition
> **In-memory storage** keeps data in the application's RAM (e.g. a `HashMap` or `ArrayList`). It is very fast but **volatile**: the data disappears when the app stops. A **database** keeps data on disk in a separate server. It is slower (network + disk), but **persistent**: the data survives restarts until you delete it.

| Term | Definition |
|---|---|
| **Volatile storage** | The data is lost when power goes off or the process stops (RAM). |
| **Persistent / non-volatile storage** | The data survives restarts (disk, database). |
| **Latency** | The time between sending a request and getting the response. |
| **Latency spike** | A sudden jump in response time, e.g. after adding a DB call. |
| **Trade-off** | You gain one thing by giving up another. |

## 🧒 Explain Like I'm New
- **In-memory** = notes on a **whiteboard** in your room. You can read them instantly. But when the cleaner wipes the board (the server restarts), everything is gone.
- **Database** = files in a **bank locker** across town. Getting there takes time (the network), and the locker room is slower to search (the disk). But your files are safe for years.

Before L21 the APIs stored employees in a `List`/`Map`. They were super fast, but after a restart all employees were gone. From L21 on we store them in **MySQL**, so the data is safe and the API is a bit slower.

## 🗺️ Diagram

```mermaid
flowchart LR
    subgraph AppServer["App Server (JVM)"]
        API[Controller] --> MEM["HashMap in RAM<br/>~ nanoseconds"]
    end
    API -- "network call" --> DB[("MySQL on disk<br/>~ milliseconds")]
    MEM -. "app restarts -> data LOST" .-> X[Empty]
    DB -. "app restarts -> data SAFE" .-> Y[Still there]
```

```mermaid
sequenceDiagram
    participant C as Client
    participant A as App
    participant D as Database
    C->>A: GET /employees/1
    Note over A: In-memory: map.get(1) - instant
    A->>D: SELECT ... WHERE id = 1
    Note over A,D: network trip + disk read = latency spike
    D-->>A: row
    A-->>C: JSON
```

## 💻 Example
```java
// ❌ In-memory (before L21) - fast but volatile
@Service
public class EmployeeService {
    private final Map<Integer, Employee> store = new HashMap<>();

    public void createEmployee(Employee e) { store.put(e.getId(), e); }
    public Employee getEmployee(Integer id) { return store.get(id); }
}
// restart the app -> store is empty again
```

```java
// ✅ Database (L21 onwards) - persistent
@Service
public class EmployeeService {
    @Autowired EmployeeRepository employeeRepository;   // talks to MySQL

    public void createEmployee(Employee e) { employeeRepository.createEmployee(e); }
}
// restart the app -> employees are still in the employees table
```

| | In-Memory (HashMap) | Database (MySQL) |
|---|---|---|
| Speed | ⚡ Very fast (RAM) | 🐢 Slower (network + disk) |
| Survives restart? | ❌ No | ✅ Yes |
| Shared by many app servers? | ❌ Each server has its own copy | ✅ One common source of truth |
| Size limit | RAM of one machine | Disk (much bigger) |
| Querying (filter, sort, join) | Write it yourself | SQL does it |

**When to use which?**
- Use a **database** for business data you can't lose: employees, orders, payments.
- Use **in-memory** for temporary or derived data: caches, counters, sessions. (Later in the course: caching and Redis, which give you the speed of memory in front of a DB.)

## ⚠️ Common Mistakes & Gotchas
- **Expecting DB calls to be as fast as a map lookup.** Every query is a network round trip, so avoid calling the DB inside loops.
- **Keeping important data only in memory.** Running 2+ app servers or restarting the app causes data loss and inconsistency.
- **"Persistent" doesn't mean "can never be lost".** A `DELETE` or `DROP` still removes data. It just isn't lost *by accident on restart*.

## 📝 From Your Notes (clarified)
Your notes don't cover this, but the class code comment says it well:
*"Memory data structure — fast / latency will be less + volatile storage ... Database — slow ... + non-volatile / persistent storage (data will not be deleted unless and until you hard delete it)"* ✅

## ✅ Quick Recap
- In-memory: **fast + volatile**.
- Database: **slower + persistent**.
- Adding a DB adds network and disk time, which shows up as a **latency spike**.
- Real systems use a DB as the source of truth, and often add a cache for speed.

## 🧠 Check Yourself
1. Your app stores employees in a `HashMap`. The server restarts. What happens to the data?
<details><summary>Answer</summary>It's lost. RAM is volatile and the map is recreated empty.</details>

2. Name two reasons a DB call is slower than a HashMap lookup.
<details><summary>Answer</summary>(1) A network round trip to the DB server. (2) The DB may read from disk, and it also parses and plans the query.</details>

3. Why is a database better when you run 3 copies of your app behind a load balancer?
<details><summary>Answer</summary>All 3 copies read and write the same database, so they share one source of truth. With in-memory maps, each copy would have different data.</details>
