# Method Chaining & the Builder Pattern (@Builder)

> **Class:** L23 · **Section:** 02-lombok · [⬅ Prev](01-lombok-annotations.md) · [🏠 Index](../README.md) · [Next ➡](../03-jdbc-basics/01-in-memory-vs-database.md)

## 📖 Definition
> **Method chaining** means calling several methods one after another in a single expression, like `a.x().y().z()`. It works when each method **returns an object** (often `this`). The **Builder pattern** is a design pattern that uses chaining on a helper "builder" object to create complex objects step by step, setting only the fields you need, and then calling `build()`.

| Term | Definition |
|---|---|
| **Method chaining** | Each method returns an object, so you can call the next method on the result. |
| **Fluent API** | An API designed for chaining, so it reads like a sentence. |
| **Telescoping constructors** | Many constructor overloads (1 arg, 2 args, 3 args...). Hard to read and maintain. |
| **Builder** | A separate helper object that collects values and then creates the final object. |
| **@Builder (Lombok)** | Generates a static inner `EmployeeBuilder` class, a static `builder()` method, and `build()`. |

## 🧒 Explain Like I'm New
Ordering a **sandwich at Subway**:
- ❌ All-args constructor: "Give me bread, null, null, cheese, null, null, null, sauce". You must state **every** slot in the right order, even the ones you don't want.
- ✅ Builder: "Bread → cheese → sauce → **done**". You mention only what you want, by name, in any order.

**Chaining** is like a conveyor belt. Each station hands the same tray to the next station, so you can keep adding things.

## 🗺️ Diagram

```mermaid
sequenceDiagram
    participant You
    participant B as EmployeeBuilder
    participant E as Employee
    You->>B: Employee.builder()
    You->>B: .id(1)  returns builder
    You->>B: .name("demo")  returns builder
    You->>B: .build()
    B->>E: new Employee(1, "demo", null, ...)
    B-->>You: Employee object
```

```mermaid
classDiagram
    class Employee {
        -Integer id
        -String name
        +builder() EmployeeBuilder$
    }
    class EmployeeBuilder {
        -Integer id
        -String name
        +id(Integer) EmployeeBuilder
        +name(String) EmployeeBuilder
        +build() Employee
    }
    Employee *-- EmployeeBuilder : static inner class
```

## 💻 Example
**1) Method chaining by hand** (the `Person` class from L23):
```java
public class Person {
    int id;
    String name;

    public Person id(int id)       { this.id = id;     return this; } // returns itself
    public Person name(String n)   { this.name = n;    return this; }

    public static void main(String[] args) {
        Person p = new Person().id(2).name("Piyush");   // chain!
        System.out.println(p.name + " " + p.id);         // Piyush 2
    }
}
```
Why does `.name(...)` work after `.id(2)`? Because `id(2)` **returns a `Person`**, and you can call `.name()` on a `Person`.

**2) The problem: all-args constructor** (from the commented code in `SpringBootWithDbApplication`):
```java
Employee e1 = new Employee(1, "Piyush", null, null, null, null, null);
// Which null is age? Which is salary? 🤔  Easy to mix up.
```

**3) The fix: Lombok `@Builder`**
```java
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Employee {
    private Integer id;
    private String name;
    private Integer age;
    // ...
}

Employee e = Employee.builder()   // static method, called on the CLASS
        .id(1)
        .name("Piyush")
        .build();                  // other fields stay null
```

What Lombok generates (simplified):
```java
public static EmployeeBuilder builder() { return new EmployeeBuilder(); }

public static class EmployeeBuilder {
    private Integer id; private String name; private Integer age;
    public EmployeeBuilder id(Integer id)     { this.id = id;     return this; }
    public EmployeeBuilder name(String name)  { this.name = name; return this; }
    public Employee build() { return new Employee(id, name, age /* ... */); }
}
```

## ⚠️ Common Mistakes & Gotchas
- **`@Builder` alone on a JPA entity:** `@Builder` creates an all-args constructor and *removes* the default no-args one. Hibernate needs a no-args constructor to create entities, so add **both** `@NoArgsConstructor` and `@AllArgsConstructor`.
- **Normal setters return `void`**, so `new Employee().setAge(20).setName("x")` does **not** compile (see the commented line in class). Chaining needs methods that return an object.
- **Default values:** a field initialized as `int count = 5;` is ignored by the builder unless you add `@Builder.Default`.

## 📝 From Your Notes (clarified)
> *"Employee e = new Employee().builder().id(1).name("demo").build();"*

🟡 Small correction: `builder()` is a **static** method, so call it on the **class**, without `new`:
```java
Employee e = Employee.builder().id(1).name("demo").build();
```
(`new Employee().builder()` happens to compile, because Java lets you call static methods through an instance. But it creates a useless extra object, and IDEs warn about it.)

> *"Benefit of this is we can provide what are the only required variables and no need to pass all values. In allargumentsconstructor we need to pass all the values"*

✅ Exactly right. That is the main benefit of the builder.

## ✅ Quick Recap
- **Chaining** works because each method returns an object (often `this`).
- The **Builder** avoids long constructors full of `null`s and telescoping constructors.
- Lombok `@Builder` generates a static inner `EmployeeBuilder` class and `Employee.builder()`.
- Usage: `Employee.builder().id(1).name("x").build()`.
- For JPA entities, use `@Builder` together with `@NoArgsConstructor` + `@AllArgsConstructor`.

## 🧠 Check Yourself
1. Why can't you chain `new Employee().setAge(20).setName("A")` with normal setters?
<details><summary>Answer</summary>Normal setters return <code>void</code>, and you can't call a method on <code>void</code>.</details>

2. What does `build()` do?
<details><summary>Answer</summary>It calls the real <code>Employee</code> constructor with all the values collected so far (unset ones are null) and returns the finished object.</details>

3. Your entity has `@Builder` only, and Hibernate fails with "No default constructor for entity". Why?
<details><summary>Answer</summary><code>@Builder</code> adds an all-args constructor, so Java no longer provides the default no-args one. Add <code>@NoArgsConstructor</code> (and <code>@AllArgsConstructor</code>).</details>
