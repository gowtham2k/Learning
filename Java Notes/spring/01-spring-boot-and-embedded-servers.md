# 01 — Spring Boot & Embedded Servers

[⬅ Index](00-README.md) | [Next: application.properties ➡](02-application-properties-and-yaml.md)

---

## Definitions

> **Spring Framework**: a Java framework that **creates and connects your objects for you** and gives you ready-made building blocks for web APIs, databases, security and more.

> **Spring Boot**: a layer on top of Spring that **sets everything up automatically with sensible defaults** (this is called *auto-configuration*) and **puts a web server inside your application**, so you can start it with a single `java -jar app.jar`.

> **Embedded server**: a web server (such as Tomcat) that ships **inside your application as a normal library (JAR)**, so your `main()` method starts it. You don't install it separately.

> **Starter**: one Maven dependency that brings in a **bundle of related libraries**. For example, `spring-boot-starter-web` = Spring MVC + Jackson (JSON) + Tomcat.

---

## 📒 My class notes

> *What I wrote in class, lightly cleaned up. The definition above is the complete version. Lines marked ⚠️ are not fully accurate and are explained further down this page.*

- Spring has three embedded servers. These are embedded in the Spring framework itself, and the framework provides them as dependencies: ⚠️ *(they come from the Spring Boot **starters**, see §2)*
  - Jetty (Eclipse)
  - Undertow (Red Hat)
  - Tomcat (Apache)
  - Netty
- Before these, when people developed services in Java without Spring, they used to run the code in **separate servers**, e.g. a Tomcat server.
- When we include the **spring-boot-starter-web** dependency, Tomcat is added as the default embedded server. This dependency contains one of the embedded servers, which has the socket logic.
- If we want to use any other server, we exclude the Tomcat dependency from spring-boot-starter-web and add the Jetty server dependency.
- If we provide 2 or 3 servers in pom.xml, Spring will run the one available server and will not throw an error.
- Tomcat > Jetty > Undertow → priority ordering
- Java 8 → Spring Boot 2.x. Spring Boot 3.x is not compatible.
- Spring Boot 3.x → bytecode version 61.0
- Java 8 → bytecode version 52.0
- Spring Boot 3.x is only going to work with Java 17. ⚠️ *(Java 17 **or newer**, see §4)*
- `@SpringBootApplication`: used to start a Spring Boot application by initialising the application context / Spring container.

---

## 1. Life before Spring Boot vs with Spring Boot

Think of a **food truck vs a restaurant building**.
- **Old way**: you cook the food (your code), then you rent a separate restaurant building (install a Tomcat server), then move your food in (deploy a WAR file).
- **Spring Boot**: the kitchen is **built into the truck**. You drive it anywhere and start serving (`java -jar`).

```mermaid
flowchart LR
    subgraph OLD["Before Spring Boot"]
        direction TB
        O1["Write Java code"] --> O2["Package as .war file"]
        O2 --> O3["Install Tomcat server separately"]
        O3 --> O4["Copy .war into Tomcat"]
        O4 --> O5["Start Tomcat"]
    end
    subgraph NEW["With Spring Boot"]
        direction TB
        N1["Write Java code"] --> N2["Package as .jar<br/>(Tomcat is INSIDE)"]
        N2 --> N3["java -jar app.jar"]
    end
```

---

## 2. The embedded servers

| Server | Made by | When is it used? |
|--------|---------|------------------|
| **Tomcat** | Apache | **Default.** Comes automatically with `spring-boot-starter-web` |
| **Jetty** | Eclipse | Optional. Swap it in instead of Tomcat |
| **Undertow** | Red Hat | Optional. Swap it in instead of Tomcat |
| **Netty** | Netty project | Used by the **reactive** stack (`spring-boot-starter-webflux`). It is not a servlet container |

> 📝 **Small correction to the notes:** the notes say these servers are "embedded in the Spring framework itself".
> More precisely, they are **separate libraries** that the **Spring Boot starters** bring in as dependencies. Spring Boot looks at which one is on the classpath and starts it.

### What the server actually does
The server owns the **socket**: it listens on a port (default **8080**), reads the raw bytes of the HTTP request, and turns them into a Java object that Spring can work with. More on this in [05 — Servlets](05-servlets-and-dispatcher-servlet.md).

---

## 3. Switching from Tomcat to Jetty

Tomcat comes **inside** `spring-boot-starter-web`, so you must **exclude** it first and then add Jetty:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
    <exclusions>
        <!-- 1. Remove the default Tomcat -->
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-tomcat</artifactId>
        </exclusion>
    </exclusions>
</dependency>

<!-- 2. Add Jetty instead -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jetty</artifactId>
</dependency>
```

### What if 2 or 3 servers are on the classpath?
Spring Boot **does not throw an error**. It checks them in a fixed order and starts the **first one it finds**:

```mermaid
flowchart LR
    S["Application starts"] --> T{"Is Tomcat on<br/>the classpath?"}
    T -- Yes --> RT["Start Tomcat ✅"]
    T -- No --> J{"Is Jetty on<br/>the classpath?"}
    J -- Yes --> RJ["Start Jetty ✅"]
    J -- No --> U{"Is Undertow on<br/>the classpath?"}
    U -- Yes --> RU["Start Undertow ✅"]
    U -- No --> NO["No web server<br/>(app runs as a plain program)"]
```

**Priority: Tomcat > Jetty > Undertow**

---

## 4. Java version and Spring Boot version

### Definition
> **Bytecode (class file) version**: when you compile `.java` into a `.class` file, the compiler stamps a **version number** on it. A JVM **can't run** a class file stamped with a version newer than itself.

| Java version | Class file version |
|--------------|-------------------|
| Java 8 | **52** |
| Java 11 | 55 |
| Java 17 | **61** |
| Java 21 | 65 |

Spring Boot **3.x** is compiled for Java 17 (version **61**). A Java 8 JVM only understands up to **52**, so it fails with:

```
java.lang.UnsupportedClassVersionError: ... class file version 61.0,
this version of the Java Runtime only recognizes class file versions up to 52.0
```

```mermaid
flowchart LR
    J8["Your JDK = Java 8"] --> B2["Spring Boot 2.x ✅"]
    J8 -.->|"❌ UnsupportedClassVersionError"| B3["Spring Boot 3.x"]
    J17["Your JDK = Java 17 or newer"] --> B3
    J17 --> B2
```

> 📝 **Small correction:** the notes say "Spring Boot 3.x will **only** work with Java 17". It is **Java 17 or newer** (17, 21, ...).

👉 The class project uses **Spring Boot 2.7.9 with Java 1.8**, which is why it works on Java 8 (see `pom.xml`).

---

## 5. `@SpringBootApplication`: the starting point

```java
@SpringBootApplication
public class DemoBeansApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoBeansApplication.class, args); // starts everything
    }
}
```

`SpringApplication.run(...)` does all the startup work: it creates the **IoC container** ([08](08-inversion-of-control.md)), scans for beans ([10](10-component-scanning.md)) and starts the embedded server.

---

## 🗣️ How to explain it (if someone asks)

> **"What is Spring Boot? How is it different from Spring?"**
>
> "Spring is a Java framework whose main job is to **create and connect the objects** of my application. That's IoC and dependency injection. Spring Boot is built **on top of** Spring and removes the setup work: it **auto-configures** things based on the dependencies I add, and it comes with an **embedded server** like Tomcat. So I just run the jar and my API is up. There's no separate server to install and no WAR to deploy."

> **"What is an embedded server, and how do you change it?"**
>
> "The web server is packaged **inside** my application as a library. `spring-boot-starter-web` gives me **Tomcat** by default. To switch, I **exclude** `spring-boot-starter-tomcat` and **add** `spring-boot-starter-jetty` or `-undertow`. If more than one is on the classpath, Boot doesn't fail. It picks Tomcat first, then Jetty, then Undertow."

**Likely follow-ups:**
- **"Why can't Spring Boot 3 run on Java 8?"** Boot 3 is compiled for Java 17 (class file version 61). A Java 8 JVM only understands up to 52, so it throws `UnsupportedClassVersionError`.
- **"What does `@SpringBootApplication` do?"** It combines `@SpringBootConfiguration` + `@EnableAutoConfiguration` + `@ComponentScan`. In other words, it marks the main config class, turns on auto-configuration, and scans the current package for beans.

---

## ✅ Key takeaways
- Spring Boot = Spring + auto-configuration + an embedded server.
- `spring-boot-starter-web` brings **Tomcat** by default.
- To change the server: **exclude** Tomcat and **add** Jetty or Undertow.
- If several servers are present, the order is Tomcat > Jetty > Undertow, and there is no error.
- Spring Boot 3 needs **Java 17+**. Spring Boot 2 works with Java 8.

[⬅ Index](00-README.md) | [Next: application.properties ➡](02-application-properties-and-yaml.md)
