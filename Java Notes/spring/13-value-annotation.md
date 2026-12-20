# 13 — `@Value`: Injecting Properties

[⬅ Previous: Types of DI](12-types-of-dependency-injection.md) | [Index](00-README.md) | [Next: Bean Scopes ➡](14-bean-scopes.md)

---

## Definition

> **@Value**: injects **one single value** from configuration (usually `application.properties`) into a **field, constructor parameter, or method parameter**. The syntax is `@Value("${property.key}")`.

DI is not only for objects! The instructor's notes list three kinds of injection:
1. Injecting **our own classes** → `@Component` + `@Autowired` ([11](11-dependency-injection.md))
2. Injecting **properties from `application.properties`** → **`@Value`** (this page)
3. Injecting **library classes** (e.g. `ObjectMapper`) → `@Bean` ([15](15-configuration-and-bean.md))

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- `@Value`? *(only the heading in my notes, explained on this page)*

**Instructor's notes (`notes.txt` / class code):**
- Dependency injection:
  - how to inject **our own classes** that we have defined
  - how to inject **properties defined in `application.properties`** via `@Value`
  - how to inject / create a bean of **already existing library classes**
- Class code: `OtherController(@Value("${my-app.count.value}") Integer count)` with `my-app.count.value=10` in `application.properties`.

---

## 1. How it works

```mermaid
flowchart LR
    P["application.properties<br/>my-app.count.value=10"] -- "Spring reads the text 10" --> CONV["Converts the String '10'<br/>to the field's type (Integer)"]
    CONV --> F["@Value(my-app.count.value)<br/>Integer count = 10"]
```

Change `10` to `20` in the file, restart, and the code gets `20`. **No code change needed.**

---

## 2. Two ways to use it

### a) On a field
```java
@Value("${my-app.count.value}")
private Integer count;
```

### b) On a constructor parameter (from `OtherController`)
```java
OtherController(@Value("${my-app.count.value}") Integer count) {
    logger.info("Inside constructor ... count - {}", count);   // 10
    if (count > 10) {
        System.out.println("I am happy");
    } else {
        System.out.println("I am sad");   // <- printed, because 10 > 10 is false
    }
    this.count = count;
}
```

> The same timing rule as [12](12-types-of-dependency-injection.md) applies: a **field** marked `@Value` is still **null inside the constructor**. If you need the value in the constructor (like the `if` above), take it as a **constructor parameter**.

```mermaid
flowchart TB
    Q{"Do you need the value<br/>INSIDE the constructor?"}
    Q -- Yes --> C["Use @Value on a<br/>constructor parameter"]
    Q -- No --> E["Field or constructor<br/>both are fine"]
```

---

## 3. Default values

If the key might be missing, give a default after a colon:
```java
@Value("${my-app.count.value:5}")   // uses 5 if the key is not defined
private Integer count;
```

---

## 4. Things that go wrong

| Mistake | What happens |
|---------|--------------|
| Key is missing and there is no default | App fails: `Could not resolve placeholder 'my-app.count.value'` |
| Type mismatch, e.g. `my-app.count.value=ten` but the field is `Integer` | App fails: `Failed to convert value of type 'java.lang.String' to required type 'java.lang.Integer'` |
| Forgot `${ }`, e.g. `@Value("my-app.count.value")` | **No error!** The field gets the literal text `"my-app.count.value"` (and fails to convert if the field is an `Integer`) |
| `@Value` on a `static` field | Ignored, so the value stays null (same as `@Autowired`) |
| Constructor param `Integer count` **without** `@Value` | App fails: Spring looks for a **bean** of type `Integer` ([12](12-types-of-dependency-injection.md)) |

---

## 5. Where can the value come from?

> 📝 **Small addition to the class discussion:** the class said values come from `application.properties`. That's the most common place, but Spring also reads **environment variables**, **command-line arguments** and more. Command-line values override the file:

```bash
java -jar demo-beans.jar --my-app.count.value=20
```

---

## 6. `@Value` vs `@ConfigurationProperties`

| | `@Value` | `@ConfigurationProperties` ([02](02-application-properties-and-yaml.md)) |
|---|---|---|
| Best for | 1–2 single values | A **group** of related values with the same prefix |
| Where | Field / constructor parameter | A dedicated class with getters/setters |
| Default value | `${key:default}` | Field initial value |

---

## 🗣️ How to explain it (if someone asks)

> **"How do you read a value from `application.properties` in code?"**
>
> "With `@Value("${key}")` on a field or a constructor parameter. Spring resolves the placeholder at startup and **converts the text to the field's type**, for example `"10"` to `Integer`. I can give a default with `${key:default}`. If the key is missing and has no default, or the type doesn't match, the app **fails at startup**, which is good because I find the problem early. For many related properties, I prefer `@ConfigurationProperties`."

**Likely follow-ups:**
- **"Field or constructor parameter?"** If I need the value **inside the constructor**, it must be a constructor parameter, because a `@Value` field is still null at that point.
- **"Can the value come from somewhere other than the file?"** Yes: environment variables, or command-line arguments like `--my-app.count.value=20`. These override the file.
- **"Does `@Value` work on static fields?"** No. Like `@Autowired`, it's ignored.

---

## ✅ Key takeaways
- `@Value("${key}")` injects one property value. Spring converts the text to the right type.
- Use `${key:default}` to avoid startup failure when the key is missing.
- Need the value inside the constructor? Use `@Value` on a **constructor parameter**.
- A wrong type or missing key means the **application fails to start**. That's good: you find the problem early.

[⬅ Previous](12-types-of-dependency-injection.md) | [Index](00-README.md) | [Next: Bean Scopes ➡](14-bean-scopes.md)
