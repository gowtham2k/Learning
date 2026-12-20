# PUT vs PATCH — Full Update vs Partial Update

> **Class:** L23 / L26 · **Section:** 07-rest-apis-and-transactions · [⬅ Prev](../06-spring-data-repositories/04-save-upsert-persist-merge.md) · [🏠 Index](../README.md) · [Next ➡](02-safe-and-unsafe-http-methods.md)

## 📖 Definition
> **PUT** *replaces* the whole resource. The client sends the **complete** object, and whatever it sends becomes the new state. **PATCH** *partially updates* a resource. The client sends **only the fields that changed**, and every other field stays as it was.

| Term | Definition |
|---|---|
| **PUT** | HTTP method for full replacement. A missing field means "make it empty/null". |
| **PATCH** | HTTP method for partial modification. A missing field means "don't touch it". |
| **Merge (object merge)** | Copying the non-null fields from one object (incoming) onto another (from the DB). |
| **`@PutMapping` / `@PatchMapping`** | Spring annotations that map PUT / PATCH requests to a controller method. |

## 🧒 Explain Like I'm New

You have a **profile form** on a website.

- **PUT** is like **re-filling the entire form** and submitting it. If you leave "Name" blank, your name becomes blank.
- **PATCH** is like a **sticky note**: "change my age to 31". Nothing else on the form should change.

The tricky part: in Spring, both requests arrive as an `Employee` object. For PATCH, every field you didn't send is **`null`**. If you pass that object straight to `save()`, Hibernate's `merge` writes those `null`s into the database and **wipes out the data**. So for PATCH we must **merge** carefully first.

## 🗺️ Diagram

**Correct PATCH flow:**
```mermaid
flowchart TD
    A["PATCH /employees/7<br/>body: age = 31"] --> B["findById(7)"]
    B -->|"not found"| X["404 Not Found"]
    B -->|"found"| C["existing employee from DB"]
    C --> D{"For each field:<br/>incoming value != null?"}
    D -->|yes| E["copy it onto existing"]
    D -->|no| F["keep DB value"]
    E --> G["save(existing)"]
    F --> G
    G --> H["UPDATE employees ... where id=7"]
```

## 💻 Example

**Controller (L26):**
```java
@PutMapping("/employees/{id}")
public Employee updateEmployee(@PathVariable("id") Integer id, @RequestBody Employee employee) {
    return employeeService.updateEmployee(id, employee);
}

@PatchMapping("/employees/{id}")
public Employee updateEmployee2(@PathVariable("id") Integer id, @RequestBody Employee employee) {
    return employeeService.updateEmployeePartial(id, employee);
}
```

**PUT in the service** works because the client sends everything:
```java
public Employee updateEmployee(Integer id, Employee employee) {
    employee.setId(id);                        // tell Hibernate WHICH row
    return employeeRepository.save(employee);  // merge -> UPDATE all columns
}
```

**PATCH in class was left unfinished:**
```java
public Employee updateEmployeePartial(Integer id, Employee newEmployee) {
    newEmployee.setId(id);
    Employee employeeFromDB = getEmployee(id);   // fetched... but never used!
    return employeeRepository.save(newEmployee); // saves the half-empty object
}
```

**What goes wrong.** Row 7 before, and after `PATCH /employees/7` with body `{"age": 31}`:

| Column | Before | After (buggy PATCH) | After (correct PATCH) |
|---|---|---|---|
| name | Asha | **null** ❌ | Asha |
| age | 28 | 31 | 31 |
| department | TECH | **null** ❌ | TECH |
| employment_type | 0 (FULL_TIME) | **null** ❌ | 0 |
| salary | 90000 | **null** ❌ | 90000 |

Hibernate ran `update employees set age=31, department=null, employee_name=null, ... where id=7`.

**Libraries that can do the merge for you:**
- **Jackson** `objectMapper.readerForUpdating(existing).readValue(json)` applies the JSON onto an existing object.
- **MapStruct** can generate mappers with `NullValuePropertyMappingStrategy.IGNORE` (skip nulls).
- **lodash** `_.merge` is the JavaScript equivalent the instructor mentioned (for Node backends/frontends).

**Why primitives break PATCH:** if `age` were `int`, a request without `age` would give `age = 0`. You can't tell "client didn't send age" apart from "client wants age = 0". With `Integer`, "not sent" is `null`. That's another reason entities use **wrapper types**.

## 🛠️ Your Turn — Finish the PATCH method

The class code fetched the employee from the DB but never merged it. Complete it below. Steps 1 and 3 are done, and you write step 2. (Imports needed: `org.springframework.http.HttpStatus`, `org.springframework.web.server.ResponseStatusException`.)

```java
public Employee updateEmployeePartial(Integer id, Employee incoming) {
    // 1. Load the current row (404 if it doesn't exist)
    Employee existing = employeeRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee " + id + " not found"));

    // 2. Copy ONLY the fields the client actually sent (non-null) onto 'existing'
    // TODO(human): write the merge logic here (name, age, department, employmentType, salary)

    // 3. Save — 'existing' has an id, so save() does a merge (UPDATE), not an INSERT
    return employeeRepository.save(existing);
}
```

**Hints**
- Check each field of `incoming` for `null` separately. Only non-null values should overwrite `existing`.
- Don't copy `id`, `createdAt` or `updatedAt` from the request. The URL decides the id, and Hibernate manages the timestamps.
- Design question: with a "skip nulls" rule, how could a client ever **clear** a field (set it back to `null`)? Is that allowed for your API?

## ⚠️ Common Mistakes & Gotchas

- **Saving the incoming PATCH object directly** wipes every field that wasn't sent, as shown above.
- **Forgetting `setId(id)` in PUT** inserts a new row instead of updating. See [save/upsert](../06-spring-data-repositories/04-save-upsert-persist-merge.md).
- **Using primitives (`int`, `long`) in the entity** means you can't detect "field not sent".
- **Letting the client overwrite `createdAt`** corrupts audit data. Ignore those fields.
- **Under the hood, both still send a full UPDATE.** Even for PATCH, Hibernate's default UPDATE lists all columns. The difference is only *which values* you put in them.

## 📝 From Your Notes (clarified)

> *"@Update, @Patch?"*

🔧 Small naming fix: the Spring annotations are **`@PutMapping`** (for update/replace) and **`@PatchMapping`** (for partial update). There is no `@Update` or `@Patch` annotation in Spring Web. Both live in `org.springframework.web.bind.annotation`, next to `@GetMapping`, `@PostMapping` and `@DeleteMapping`.

From the L23 summary: when building PATCH, *"either use PUT where the entire updated data is sent from the front end, or implement PATCH by first retrieving the existing data from the database and then merging it with the incoming changes."* ✅ This is exactly the flow in the diagram.

## ✅ Quick Recap

- PUT = send the whole object and replace everything.
- PATCH = send only the changes and keep the rest.
- In Spring, missing JSON fields become `null`, so a naive PATCH wipes data.
- Correct PATCH: `findById` → copy non-null fields → `save(existing)`.
- Wrapper types (`Integer`) let you tell "not sent" (`null`) apart from a real value.

## 🧠 Check Yourself

1. Client sends `PUT /employees/7` with only `{"age": 31}`. What should happen to `name`?
<details><summary>Answer</summary>

It becomes `null`. PUT means "replace the whole resource", so missing fields are treated as empty. That's correct PUT behaviour, and it's why PUT clients must send everything.
</details>

2. Why did the class's `updateEmployeePartial` produce nulls?
<details><summary>Answer</summary>

It saved `newEmployee` (the half-empty request object) instead of merging it into `employeeFromDB`. `merge` copies all fields, nulls included, into the row.
</details>

3. Why is `Integer salary` better than `int salary` for PATCH?
<details><summary>Answer</summary>

If salary isn't sent, `Integer` stays `null`, so you know to skip it. `int` becomes `0`, and you'd wrongly set the salary to 0.
</details>
