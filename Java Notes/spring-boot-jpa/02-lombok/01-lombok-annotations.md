# Lombok Annotations (Goodbye Boilerplate)

> **Class:** L21 / L23 · **Section:** 02-lombok · [⬅ Prev](../01-spring-basics/03-primary-and-qualifier.md) · [🏠 Index](../README.md) · [Next ➡](02-builder-pattern-and-method-chaining.md)

## 📖 Definition
> **Lombok** is a Java library that **generates common code at compile time** (getters, setters, constructors, `toString`, ...) from annotations. Your source file stays short, and the compiled `.class` file still contains the full methods.

| Annotation | What it generates |
|---|---|
| **Boilerplate** | (term) Repetitive code that every class needs but that holds no real logic. |
| `@Getter` | `getX()` for every field (or for one field if placed on that field). |
| `@Setter` | `setX(value)` for every non-final field. |
| `@ToString` | `toString()` → `Employee(id=1, name=Piyush, ...)` |
| `@EqualsAndHashCode` | `equals()` and `hashCode()` based on the fields. |
| `@NoArgsConstructor` | `public Employee() {}` |
| `@AllArgsConstructor` | A constructor taking **every** field in order. |
| `@RequiredArgsConstructor` | A constructor for `final` / `@NonNull` fields only. |
| `@Data` | `@Getter` + `@Setter` + `@ToString` + `@EqualsAndHashCode` + `@RequiredArgsConstructor` |
| `@Builder` | The builder pattern (see the [next page](02-builder-pattern-and-method-chaining.md)). |

## 🧒 Explain Like I'm New
Imagine filling in a long form where 80% of the fields are always the same. Lombok is a **rubber stamp**: you stamp `@Getter`, and it writes all the getters for you.

The important part: the stamping happens **while compiling**, not while the app runs. The compiler sees the annotation, and Lombok quietly adds the methods into the bytecode. That's why `employee.getName()` works even though you never typed `getName()`.

The class `Employee` had 7 fields, which means about **60 lines** of getters and setters. With Lombok it is 2 lines.

## 🗺️ Diagram

```mermaid
flowchart LR
    A["Employee.java<br/>@Getter @Setter<br/>(fields only)"] --> B["javac + Lombok<br/>annotation processor"]
    B --> C["Employee.class<br/>getId(), setId(),<br/>getName(), ..."]
    C --> D[JVM runs it]
    E["IDE (IntelliJ)<br/>needs Lombok plugin +<br/>annotation processing ON"] -.-> A
```

## 💻 Example
**Without Lombok** (what the class actually used when the IDE broke):
```java
public class Employee {
    private Integer id;
    private String name;
    // ... 5 more fields

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    // ... 10 more methods 😩
}
```

**With Lombok** (L21 `spring_boot_with_db_2`):
```java
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Employee {
    private Integer id;
    private String name;
}
// employee.getName(), employee.setId(5) all work ✅
```

**Full kit:**
```java
@Data                 // getters, setters, toString, equals/hashCode, required-args ctor
@NoArgsConstructor    // Employee()
@AllArgsConstructor   // Employee(id, name, age, department, ...)
public class Employee { ... }
```

**pom.xml setup** (from class):
```xml
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>   <!-- only needed at compile time -->
</dependency>

<!-- in maven-compiler-plugin: tell javac to run Lombok -->
<annotationProcessorPaths>
    <path>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
    </path>
</annotationProcessorPaths>
```

## ⚠️ Common Mistakes & Gotchas
- **"Cannot find symbol getName()" in the IDE** (this happened in class!). Check that:
  1. the Lombok **plugin** is installed in IntelliJ,
  2. **Settings → Build → Compiler → Annotation Processors → Enable** is ticked,
  3. you have done **Clean + Rebuild** (this fixed it in L24).
- **Plugin vs dependency:** the *plugin* helps the **IDE** understand Lombok. The *dependency* lets the **compiler** generate the code. You need both.
- **`@Data` on JPA entities:** be careful. The generated `equals/hashCode/toString` read *every* field. With relationships (`@OneToMany` ...) this can cause infinite loops or load lots of data from the DB. For entities, prefer `@Getter @Setter` (+ constructors).
- **`@AllArgsConstructor` order** follows the field order. If you reorder fields, callers may silently pass values to the wrong field.

## 📝 From Your Notes (clarified)
> *"it will generates getters and getters if we add an annotation @Data (getters, setters, constructor)"*

🟡 Small correction: `@Data` gives **getters, setters, `toString`, `equals`, `hashCode` and a *required-args* constructor** (only for `final`/`@NonNull` fields). It does **not** give an all-args constructor. If your class has no final fields, that constructor has no parameters. Add `@AllArgsConstructor` / `@NoArgsConstructor` yourself when you need them.

> *"It provides @AllArgumentsConstructor, @NoArgumentsConstructor, @ToString"*

✅ The idea is right. The exact names are **`@AllArgsConstructor`** and **`@NoArgsConstructor`** (no "uments"). The compiler will complain if you spell them differently.

## ✅ Quick Recap
- Lombok generates boilerplate code at **compile time** using an annotation processor.
- `@Getter`, `@Setter`, `@ToString`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder` are the most common annotations.
- `@Data` = getters + setters + toString + equals/hashCode + **required**-args constructor.
- You need the IDE plugin, annotation processing enabled, and the Maven dependency.
- Use `@Data` carefully on JPA entities.

## 🧠 Check Yourself
1. Does Lombok generate code at runtime or at compile time?
<details><summary>Answer</summary>At <b>compile time</b>. The generated methods are inside the compiled <code>.class</code> file.</details>

2. A class has fields `Integer id; String name;` (not final) and only `@Data`. Can you call `new Employee(1, "A")`?
<details><summary>Answer</summary>No. <code>@Data</code> only adds a required-args constructor, and there are no final fields, so the constructor is empty. Add <code>@AllArgsConstructor</code>.</details>

3. The Maven build works, but IntelliJ shows red errors on `getName()`. What's likely wrong?
<details><summary>Answer</summary>The IDE side: the Lombok plugin is missing or annotation processing is disabled. Fix it and do Clean + Rebuild.</details>
