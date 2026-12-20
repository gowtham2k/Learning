# 03 — Annotations & Reflection

[⬅ Previous: application.properties](02-application-properties-and-yaml.md) | [Index](00-README.md) | [Next: HTTP Methods ➡](04-http-methods-and-status-codes.md)

---

## Definitions

> **Annotation**: a **label** starting with `@` that you put on a class, method, field or parameter. **By itself it does nothing**. It is just extra information (*metadata*). Some other code (the compiler, or Spring at runtime) **reads the label and acts on it**.

> **Meta-annotation**: an annotation that is placed **on another annotation** to describe it (for example `@Target`, `@Retention`, `@Documented`).

> **Reflection**: a Java API in the JDK (`java.lang.reflect`) that lets a program **look inside classes while it is running**: their name, methods, parameters, fields and **annotations**. It can even call those methods.

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- `@Target`: where we are writing the annotation
- `@Retention`
- `@Documented`
- These three are boilerplate or default annotations which are present on top of every annotation. ⚠️ *(very common, but not mandatory. See §2)*
- *(from "Spring boot 2")* An entity (the dispatcher servlet) has to call the controller class. Can it identify how many functions are in the controller? **Yes, using the Reflection API.** Reflection is in the JDK. It helps to identify a class name, how many functions there are, the arguments of a function. All of this **at runtime**.
- Using reflection, the dispatcher servlet is able to identify how many functions there are and which annotations are written on them.

---

## 1. Annotations are sticky notes

Picture a parcel with a sticker saying **"FRAGILE"**.
The sticker doesn't change the parcel. But the delivery person **reads** the sticker and handles the parcel carefully.

```mermaid
flowchart LR
    A["Your class<br/>@RestController<br/>class TestController"] -- "has a label" --> B["Spring reads the label<br/>at startup (reflection)"]
    B --> C["Spring acts on it:<br/>creates the object and<br/>registers its API URLs"]
```

Without Spring reading it, `@RestController` would be just a useless sticker.

---

## 2. The three meta-annotations: `@Target`, `@Retention`, `@Documented`

This is the **real source code** of `@RestController` in Spring:

```java
@Target(ElementType.TYPE)            // can be used on classes only
@Retention(RetentionPolicy.RUNTIME)  // label is still visible while the app runs
@Documented                          // show it in the Javadoc
@Controller                          // <- RestController "includes" Controller
@ResponseBody                        // <- and ResponseBody
public @interface RestController {
    String value() default "";
}
```

| Meta-annotation | Question it answers | Common values |
|-----------------|---------------------|---------------|
| `@Target` | **Where** can I put this annotation? | `TYPE` (class), `METHOD`, `FIELD`, `PARAMETER`, `CONSTRUCTOR` |
| `@Retention` | **How long** is the label kept? | `SOURCE` (dropped by the compiler), `CLASS` (in the .class file but invisible at runtime), `RUNTIME` (visible at runtime) |
| `@Documented` | Should it appear in **Javadoc**? | present or absent |

```mermaid
flowchart LR
    S["SOURCE<br/>only in .java file<br/>e.g. @Override"] --> C["CLASS<br/>in .class file<br/>but JVM ignores it"] --> R["RUNTIME<br/>visible while app runs<br/>Spring can read it ✅"]
```

> 📝 **Small correction to the notes:** the notes say these three are "present on top of every annotation".
> They are **very common**, but **not mandatory**. Note this important default: if you leave out `@Retention`, the default is `CLASS`, which means **reflection cannot see it at runtime**. All Spring annotations use `RUNTIME`.

### Bonus: this explains `RestController = Controller + ResponseBody`
Look at the source above. `@RestController` **carries** `@Controller` and `@ResponseBody` on itself. So writing `@RestController` is the same as writing both. See [06 — Controllers](06-controllers-and-request-handling.md).

---

## 3. Reflection: how Spring "sees" your annotations

Question from the notes: *"How does the DispatcherServlet know how many functions are in the controller and which annotations they have?"*
**Answer: reflection.**

### Try it yourself: make your own annotation and read it

```java
import java.lang.annotation.*;
import java.lang.reflect.Method;

// 1. Create an annotation
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@interface MyGetMapping {
    String value();       // the URL
}

// 2. Use it
class MyController {
    @MyGetMapping("/greet")
    public String greet() { return "Hello"; }

    public String helper() { return "not an API"; }
}

// 3. Read it with reflection, like a mini Spring!
public class MiniSpring {
    public static void main(String[] args) throws Exception {
        for (Method m : MyController.class.getDeclaredMethods()) {
            if (m.isAnnotationPresent(MyGetMapping.class)) {
                String url = m.getAnnotation(MyGetMapping.class).value();
                System.out.println("Map URL " + url + " -> method " + m.getName());
                // Spring would store this in a map and later call m.invoke(controllerObject)
            }
        }
    }
}
// Output: Map URL /greet -> method greet
```

The `helper()` method is ignored because it has no label.

```mermaid
sequenceDiagram
    participant S as Spring (startup)
    participant R as Reflection API
    participant C as TestController.class
    S->>R: Give me all methods of TestController
    R->>C: inspect class
    R-->>S: greet(), getDetails()
    S->>R: Which annotations are on greet()?
    R-->>S: @GetMapping("/greet")
    S->>S: Save in map: GET /greet -> TestController.greet()
```

The instructor wrote this idea as pseudo-code in `TestController.java`:
```java
// Annotations[] annotations = reflection.getAllAnnotations(TestController.greet)
// if (annotation.isInstanceOf(GetMapping.class)) { ... }
```

---

## 🗣️ How to explain it (if someone asks)

> **"What is an annotation, and how does Spring use it?"**
>
> "An annotation is **metadata**: a label on a class, method, field or parameter. On its own it does **nothing**. Some code has to read it. Spring's annotations have **RUNTIME retention**, so at startup Spring uses **Java reflection** to scan my classes. It sees labels like `@RestController` or `@GetMapping` and acts on them. For example, it creates the object and registers the URL."

> **"What are `@Target` and `@Retention`?"**
>
> "They are **meta-annotations**, meaning annotations placed on other annotations. `@Target` says **where** an annotation can be used: class, method, field and so on. `@Retention` says **how long** it is kept: `SOURCE`, `CLASS` or `RUNTIME`. Only `RUNTIME` annotations are visible to reflection while the app runs."

**Likely follow-ups:**
- **"What is reflection?"** A JDK API (`java.lang.reflect`) that lets code **inspect classes at runtime**: their methods, parameters, fields and annotations. It can also **invoke** those methods. That's how a framework can call my methods without knowing my classes when the framework was compiled.
- **"Why is `@RestController` the same as `@Controller` + `@ResponseBody`?"** Because the `@RestController` annotation is itself annotated with both. Annotations can be composed.

---

## ✅ Key takeaways
- An annotation is just a **label**. A framework must **read** it for anything to happen.
- `@Target` = where it can go. `@Retention` = how long it lives. `@Documented` = shown in Javadoc.
- Spring annotations use `RUNTIME` retention so that **reflection** can read them while the app runs.
- Reflection lets Spring discover your classes, methods and annotations, and call your methods.

[⬅ Previous](02-application-properties-and-yaml.md) | [Index](00-README.md) | [Next: HTTP Methods ➡](04-http-methods-and-status-codes.md)
