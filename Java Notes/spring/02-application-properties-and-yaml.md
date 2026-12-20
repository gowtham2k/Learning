# 02 — application.properties & YAML

[⬅ Previous: Spring Boot & Servers](01-spring-boot-and-embedded-servers.md) | [Index](00-README.md) | [Next: Annotations ➡](03-annotations-and-reflection.md)

---

## Definitions

> **application.properties**: a configuration file in `src/main/resources` where you keep **settings as `key=value` pairs**, outside your Java code. You can change how the app behaves **without changing or recompiling code**.

> **application.yml / application.yaml**: the **same settings written in YAML format**, which uses indentation instead of repeating prefixes.

> **Auto-configuration**: Spring Boot looks at the libraries on your classpath and at your properties, and **creates the needed beans for you automatically**. This code lives in the `spring-boot-autoconfigure` jar.

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- We can use `application.properties` or `application.yaml` / `.yml`.
- If we use both properties and xml file, Spring will take the properties/values from the default `application.properties`. ⚠️ *(YAML, not XML. Both are loaded, and properties wins only when the **same key** is in both. See §3)*
- We have to use either one of them, not both.
- `@ConfigurationProperties`: used to wire the properties defined in the `application.properties` file, using the auto-configure jar.
- `spring-configuration-metadata.json`: here we can find the properties of Spring.

---

## 1. Why keep settings in a file?

Imagine the TV remote's volume is **hard-coded** inside the TV. To change it you would need to open the TV and re-solder it!
A properties file is the **remote control**: change one line and restart. No code changes needed.

```mermaid
flowchart LR
    P["application.properties<br/>server.port=9090<br/>my-app.count.value=10"] --> SB["Spring Boot reads it<br/>at startup"]
    SB --> T["Tomcat starts on 9090"]
    SB --> C["Your code gets count = 10<br/>(via @Value)"]
```

---

## 2. The same settings in both formats

From the class project (`src/main/resources/application.properties`):

```properties
spring.application.name=demo-beans
logging.level.root=debug
my-app.count.value=10
```

The same thing in `application.yml`:

```yaml
spring:
  application:
    name: demo-beans
logging:
  level:
    root: debug
my-app:
  count:
    value: 10
```

- `spring.*`, `logging.*`, `server.*` are **built-in** keys that Spring understands.
- `my-app.count.value` is a **custom** key that we made up. Our own code reads it (see [13 — @Value](13-value-annotation.md)).

---

## 3. What if both files exist?

> 📝 **Correction to the notes:** the notes say "properties **and xml** file". It should be **properties and YAML** (Spring Boot doesn't use an XML file for this).

Spring Boot **loads both files and merges them**. If the **same key** appears in both, the value from **`.properties` wins**.

```mermaid
flowchart TB
    A["application.properties<br/>server.port=8081"] --> M{"Same key<br/>in both files?"}
    B["application.yml<br/>server:<br/>  port: 9090"] --> M
    M -- "Yes" --> W["properties wins<br/>port = 8081"]
    M -- "No" --> X["Both keys are used"]
```

✅ **Best practice:** pick **one** format for the project, so nobody gets confused about where a value comes from.

---

## 4. Where can I see all built-in properties?

> **spring-configuration-metadata.json**: a file inside the `spring-boot-autoconfigure` jar (folder `META-INF/`). It lists **every built-in property** with its type, default value and description. Your IDE uses it for **auto-complete**.

In IntelliJ: *External Libraries → spring-boot-autoconfigure-2.7.9.jar → META-INF → spring-configuration-metadata.json*

Example entry:
```json
{
  "name": "server.port",
  "type": "java.lang.Integer",
  "description": "Server HTTP port.",
  "defaultValue": 8080
}
```

---

## 5. `@ConfigurationProperties`: bind a group of properties to a class

> **@ConfigurationProperties**: takes **all properties that start with a given prefix** and copies them into the fields of a Java object.

Use it when you have **many related settings**. Use `@Value` ([13](13-value-annotation.md)) when you need **just one**.

```properties
my-app.count.value=10
my-app.count.max=50
```

```java
@Component
@ConfigurationProperties(prefix = "my-app.count")
public class CountProperties {
    private Integer value;   // <- my-app.count.value = 10
    private Integer max;     // <- my-app.count.max   = 50

    // Getters AND setters are required, because Spring uses the setters to fill the fields
    public Integer getValue() { return value; }
    public void setValue(Integer value) { this.value = value; }
    public Integer getMax() { return max; }
    public void setMax(Integer max) { this.max = max; }
}
```

```mermaid
flowchart LR
    P["my-app.count.value=10<br/>my-app.count.max=50"] -- "prefix my-app.count" --> O["CountProperties bean<br/>value = 10<br/>max = 50"]
    O -- "@Autowired" --> S["Any service or controller"]
```

Spring Boot itself uses this a lot. For example, `server.port` is bound to a `ServerProperties` class by auto-configuration.

---

## 🗣️ How to explain it (if someone asks)

> **"How do you configure a Spring Boot application?"**
>
> "I keep settings **outside the code**, in `application.properties` or `application.yml` under `src/main/resources`. That covers things like `server.port`, logging levels, database URLs, and my own custom keys. Spring Boot reads the file at startup, so I can change behaviour without recompiling. For a **single value** I use `@Value`. For a **group of related values** with the same prefix, I bind them to a class with `@ConfigurationProperties`."

**Likely follow-ups:**
- **"What if both `.properties` and `.yml` exist?"** Both are loaded and merged. If the same key is in both, `.properties` wins. In practice a project sticks to one format.
- **"How do you know which built-in properties exist?"** They're listed in `spring-configuration-metadata.json` inside the `spring-boot-autoconfigure` jar. The IDE uses it for auto-complete.
- **"Can a property be overridden without editing the file?"** Yes, with a command-line argument (`--server.port=9090`) or an environment variable. Those take priority over the file.

---

## ✅ Key takeaways
- Settings go in `application.properties` **or** `application.yml`. Use one, not both.
- If both exist, both are loaded and **properties wins** when a key clashes.
- `spring-configuration-metadata.json` is the catalog of built-in properties.
- `@ConfigurationProperties(prefix=...)` binds a **group** of properties to a class.

[⬅ Previous](01-spring-boot-and-embedded-servers.md) | [Index](00-README.md) | [Next: Annotations ➡](03-annotations-and-reflection.md)
