# CRUD Operations with JpaRepository (and `Optional`)

> **Class:** L26 · **Section:** 06-spring-data-repositories · [⬅ Prev](02-repository-hierarchy-and-simplejparepository.md) · [🏠 Index](../README.md) · [Next ➡](04-save-upsert-persist-merge.md)

## 📖 Definition
> **CRUD** stands for the four basic things you do with stored data: **C**reate, **R**ead, **U**pdate, **D**elete. With Spring Data JPA, each one is a single inherited repository method call.

| Term | Definition |
|---|---|
| **`save(entity)`** | Create *or* update a row. Returns the saved entity, with the generated id filled in. |
| **`findById(id)`** | Read one row. Returns `Optional<Employee>`, which is empty if no row has that id. |
| **`findAll()`** | Read all rows into a `List<Employee>`. |
| **`deleteById(id)`** | Delete the row with that id. |
| **`getReferenceById(id)`** (old name `getById`) | Returns a **lazy proxy** without hitting the database. The DB is queried only when you first read a field. |
| **`Optional<T>`** | A Java 8 container that holds **either one value or nothing**. It forces you to think about the "not found" case. |

## 🧒 Explain Like I'm New

**`Optional` is a gift box.** When you call `findById(5)`, Spring hands you a box. Maybe employee 5 is inside, maybe the box is empty. You must open it carefully:

- `box.isPresent()` asks "is something inside?"
- `box.orElse(null)` says "give me what's inside, or `null` if empty"
- `box.orElseThrow(() -> new ...)` says "give me what's inside, or **shout an error** if empty"

**`getById` / `getReferenceById` is an IOU note.** Instead of fetching the employee, Hibernate gives you a placeholder that says "I'll fetch it when you need it." No database trip happens yet. You only find out the employee doesn't exist later, when you try to read `employee.getName()`. That surprise is why `findById` is usually the safer choice.

## 🗺️ Diagram

```mermaid
flowchart TD
    A["GET /employees/5"] --> B["employeeService.getEmployee(5)"]
    B --> C["employeeRepository.findById(5)"]
    C --> D{"Row with id 5<br/>in MySQL?"}
    D -->|yes| E["Optional with Employee"]
    D -->|no| F["Optional.empty()"]
    E --> G["return employee as JSON"]
    F --> H["orElse(null) gives null<br/>or orElseThrow gives 404"]
```

## 💻 Example

**Service from L26 (simplified):**
```java
@Service
public class EmployeeService {

    @Autowired
    EmployeeRepository employeeRepository;

    // C - Create
    public void createEmployee(Employee employee) {
        employeeRepository.save(employee);
    }

    // R - Read one
    public Employee getEmployee(Integer id) {
        return employeeRepository.findById(id).orElse(null);   // null if not found
    }

    // R - Read all
    public List<Employee> getEmployees() {
        return employeeRepository.findAll();
    }

    // D - Delete (and return what was deleted)
    public Employee deleteEmployee(Integer id) {
        Employee toBeDeleted = getEmployee(id);   // 1. fetch first, to have something to return
        employeeRepository.deleteById(id);        // 2. then delete
        return toBeDeleted;
    }
}
```

**Endpoint → service → repository → SQL**

| REST call | Service method | Repository method | SQL (roughly) |
|---|---|---|---|
| `POST /employees` | `createEmployee` | `save(e)` | `insert into employees (...) values (...)` |
| `GET /employees/{id}` | `getEmployee` | `findById(id)` | `select ... from employees where id=?` |
| `GET /employees/all` | `getEmployees` | `findAll()` | `select ... from employees` |
| `PUT /employees/{id}` | `updateEmployee` | `save(e)` with id set | `select ...` then `update employees set ... where id=?` |
| `DELETE /employees?id=5` | `deleteEmployee` | `findById` + `deleteById` | `select ...` then `delete from employees where id=?` |

**Recommended: return a proper 404 instead of `null`.**
```java
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public Employee getEmployee(Integer id) {
    return employeeRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Employee " + id + " not found"));
}
```
Now `GET /employees/999` returns **HTTP 404** instead of a confusing `200` with an empty body.

**Why not `getById`?**
```java
Employee e = employeeRepository.getById(999);  // deprecated -> use getReferenceById
// No SQL ran yet! 'e' is a Hibernate proxy (placeholder).
e.getName();  // NOW the SELECT runs -> no row -> EntityNotFoundException
```
And if a controller returns that proxy directly, Jackson may fail with
`No serializer found for class org.hibernate.proxy.pojo.bytebuddy.ByteBuddyInterceptor`
because it tries to turn the proxy's internal fields into JSON.

## ⚠️ Common Mistakes & Gotchas

- **Calling `.get()` on an `Optional` without checking.** `findById(999).get()` throws `NoSuchElementException`. Use `orElse` or `orElseThrow` instead.
- **Returning `null` from a GET.** The client receives `200 OK` with an empty body. Prefer a 404.
- **`deleteById` for a missing id.** In older Spring Data versions this threw `EmptyResultDataAccessException`. In Spring Data 3.x it silently does nothing. Either way, check existence first if the caller needs to know.
- **Using `getById` and returning it from a controller.** You get a lazy proxy, which causes surprise exceptions and JSON errors.
- **`findAll()` on a huge table.** It loads every row into memory. For big tables use paging: `findAll(PageRequest.of(0, 20))`.

## 📝 From Your Notes (clarified)

> *"Here we can use either get by id or findbyid, the thing is find by will return optional and we have to handle it, like throw an exception. In get by id, we have to do it manually and compiler won't suggest anything."*

✅ Right idea, with more detail:

- `findById` returns **`Optional<Employee>`**. The return type itself reminds you that "not found" can happen, so you handle it with `orElse` or `orElseThrow`.
- `getById` (renamed **`getReferenceById`**, old name deprecated) returns an `Employee` directly, so the compiler gives you no hint. Also, it **doesn't hit the DB immediately**. It returns a lazy placeholder, and a missing row only blows up later (`EntityNotFoundException`) when you read a field.
- **Rule of thumb:** use `findById` to *read and return* data. `getReferenceById` is only useful when you just need a reference to link entities (e.g. setting a foreign key) without loading the whole row.

## ✅ Quick Recap

- Create/Update → `save`, Read → `findById` / `findAll`, Delete → `deleteById`.
- `findById` returns `Optional`. Handle the empty case with `orElse` or `orElseThrow`.
- Prefer `orElseThrow(...)` with a 404 over returning `null`.
- `getById` is deprecated and lazy. Avoid it for read APIs.
- To return the deleted entity, fetch it first and then delete.

## 🧠 Check Yourself

1. What does `employeeRepository.findById(42).orElse(null)` return if there is no employee 42?
<details><summary>Answer</summary>

`null`. `findById` returns an empty `Optional`, and `orElse(null)` unwraps it to `null`.
</details>

2. You call `getReferenceById(42)` for a missing id and nothing breaks. On which line will it break?
<details><summary>Answer</summary>

On the first line that reads data from it (e.g. `e.getName()`), or during JSON serialization. That's when Hibernate runs the SELECT, finds no row, and throws `EntityNotFoundException`.
</details>

3. Why does `deleteEmployee` in class call `getEmployee(id)` *before* `deleteById(id)`?
<details><summary>Answer</summary>

To return the deleted employee's details to the client. After deleting, the row is gone and can't be fetched anymore.
</details>
