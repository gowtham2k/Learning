# Java HashMap: `put()`, `get()`, `hashCode()`, `equals()`, Collisions, and Interview Prep

> Goal: understand what Java `HashMap` does internally, follow the
> supplied `Person` example, and explain it clearly in an interview.

## 1. The big picture

A `HashMap<K, V>` stores key-value pairs.

``` java
HashMap<Person, Boolean> map = new HashMap<>();
```

-   `Person` is the key type.
-   `Boolean` is the value type.
-   Keys are used to look up values.
-   A map does not allow duplicate *equal* keys. Putting an equal key
    again updates the existing value.

**Core rule:** `hashCode()` helps locate a bucket; `equals()` checks
whether a candidate key is equal to the key being inserted or searched
for.

## 2. The `Person` objects in the example

``` java
Person p1 = new Person(10, "Jim", "Tyson");
Person p2 = new Person(10, "Jim", "Ty");
```

They are two separate objects. Their fields are:

  Field         `p1`        `p2`
  ------------- ----------- ---------
  `age`         `10`        `10`
  `firstName`   `"Jim"`     `"Jim"`
  `lastName`    `"Tyson"`   `"Ty"`

Your `equals()` implementation is:

``` java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Person person = (Person) o;
    return age == person.age
            && Objects.equals(firstName, person.firstName);
}
```

It compares only `age` and `firstName`. It deliberately does **not**
compare `lastName`.

Therefore:

``` java
p1 == p2        // false: different object references
p1.equals(p2)   // true: equal according to your equals() method
```

This is a design decision. If last name should be part of a person's
identity in the map, include it in both `equals()` and `hashCode()`.

## 3. Why both `hashCode()` and `equals()` matter

Your implementation:

``` java
@Override
public int hashCode() {
    return Objects.hash(age, firstName);
}
```

It uses the same fields as `equals()`, which is consistent.

-   **`hashCode()`** returns an integer hash value. `HashMap` uses it to
    help choose a bucket.
-   **`equals()`** decides whether two candidate keys represent the same
    logical key.

### The contract

1.  If `a.equals(b)` is `true`, then `a.hashCode() == b.hashCode()` must
    be `true`.
2.  If two objects have the same hash code, they are **not necessarily
    equal**.
3.  Unequal objects may have equal hash codes. This is a hash collision.
4.  `equals()` should be reflexive, symmetric, transitive, consistent,
    and return `false` when compared with `null`.

``` mermaid
flowchart TD
    A["Key supplied to HashMap"] --> B["Call hashCode()"]
    B --> C["Use hash to locate bucket"]
    C --> D["Inspect candidate entry or entries"]
    D --> E{"Hash matches and key is equal?"}
    E -- Yes --> F["Existing key found"]
    E -- No --> G["Continue checking bucket"]
    G --> H{"Another candidate?"}
    H -- Yes --> D
    H -- No --> I["Insert a new entry"]
    F --> J["put(): replace value"]
    F --> K["get(): return value"]
```

*Simplification:* the actual implementation also uses a spread hash,
checks references and stored hash values, and has
implementation-specific tree-bin logic.

## 4. What happens during `put()`?

Your method:

``` java
HashMap<Person, Boolean> map = new HashMap<>();

map.put(p2, false);
map.put(p1, true);
```

### First call: `map.put(p2, false)`

1.  Java obtains `p2`'s hash code.
2.  It calculates the bucket index from that hash and the table
    capacity.
3.  The bucket is empty, so an entry for `p2 -> false` is stored.

Conceptual table:

``` text
Bucket 0: empty
Bucket 1: empty
Bucket 2: empty
Bucket 3: p2 -> false
...
```

Bucket 3 is only an illustration. The real index depends on the runtime
table capacity and hash.

### Second call: `map.put(p1, true)`

1.  Java obtains `p1`'s hash code.
2.  Because `p1` and `p2` have the same `age` and `firstName`, their
    hash codes are equal.
3.  They therefore select the same bucket.
4.  The existing key is checked. `equals()` says they are equal.
5.  Java replaces the existing entry's value with `true`; it does not
    add a second mapping.

In standard Java `HashMap`, when an equal key already exists, the value
is replaced and the original key object in that node is ordinarily
retained.

``` mermaid
flowchart TD
    A["map.put(p1, true)"] --> B["Compute p1 hash"]
    B --> C["Locate same bucket as p2"]
    C --> D["Compare with stored key p2"]
    D --> E["p1.equals(p2) == true"]
    E --> F["Replace false with true"]
    F --> G["Map size remains 1"]
```

The map's conceptual final entry is:

``` text
p2 -> true
```

The key shown is `p2`, because it was inserted first and the existing
key node is retained. The stored value is now `true`.

## 5. What happens during `get()`?

Your code:

``` java
map.get(p1);
map.get(p2);
```

For `get(p1)`, the map computes the query key's hash, finds the relevant
bucket, checks candidate entries, and identifies the entry whose key is
equal to `p1`. It returns `true`.

`get(p2)` also returns `true`.

``` mermaid
flowchart TD
    A["map.get(p1)"] --> B["Compute p1 hash"]
    B --> C["Locate bucket"]
    C --> D["Check candidate key"]
    D --> E["Stored p2 is equal to p1"]
    E --> F["Return stored value: true"]
```

You do **not** need to pass the exact same object reference to `get()`.
An equal key can retrieve the value, as long as the
`equals()`/`hashCode()` contract is obeyed and the key has not been
mutated in a way that changes its equality or hash.

## 6. What your complete method prints

Given the current `Person.toString()`:

``` java
map.put(p2, false);
map.put(p1, true);

System.out.println(map);
System.out.println(map.get(p1) + " " + map.get(p2));
```

The output will ordinarily look like:

``` text
{Person{age=10, firstName='Jim', lastName='Ty'}=true}
true true
```

Why is there one map entry? Because `p1.equals(p2)` is true, and their
hash codes are equal.

Why does the printed key have `lastName='Ty'`? `p2` was the original key
inserted into the map; replacing the value using `p1` does not
ordinarily replace the stored key object.

## 7. Four useful scenarios

### Scenario A: Equal keys, same value

``` java
map.put(p1, true);
map.put(p2, true);
```

-   `p1.equals(p2)` is `true`.
-   One mapping remains.
-   The value is `true`.

### Scenario B: Equal keys, different values

``` java
map.put(p1, true);
map.put(p2, false);
```

-   `p1.equals(p2)` is `true`.
-   The second call replaces the value.
-   One mapping remains, with value `false`.

### Scenario C: Unequal keys

``` java
Person p1 = new Person(10, "Jim", "Tyson");
Person p2 = new Person(20, "Jim", "Tyson");

map.put(p1, true);
map.put(p2, false);
```

Now `equals()` returns `false` because the ages differ. Both entries can
exist. Their hashes may differ, but unequal keys are allowed to have the
same hash too.

### Scenario D: Same hash, unequal keys (collision)

Suppose two keys have the same hash but `equals()` returns `false`. They
can both be stored, even if they land in the same bucket.

``` text
Bucket 3
  |
  +-- Key A -> true
  |
  +-- Key B -> false
```

Same hash does not mean same key. `equals()` resolves the distinction.

## 8. Chaining vs. probing

### Chaining in Java `HashMap`

Java's standard `HashMap` uses a bucket array. When multiple entries
land in the same bucket, the bucket can contain linked nodes. In Java 8
and later, a heavily populated bucket may be converted to a balanced
tree when implementation thresholds and capacity conditions are met.

``` mermaid
flowchart LR
    A["Bucket 3"] --> B["Node A"]
    B --> C["Node B"]
    C --> D["Node C"]
```

This is a simplified representation. A bucket can be empty, contain one
node, contain a linked chain, or use a tree structure.

### Probing / open addressing

With open addressing, a collision causes the algorithm to look for
another slot in the table. Linear probing, for example, checks the next
slot, then the next one.

``` text
Slot 3: occupied
Slot 4: occupied
Slot 5: empty  <- new entry could go here
```

**Java's standard `HashMap` does not use open-addressing probing as its
normal collision-resolution method.** Other hash-table implementations
may use probing.

## 9. Why changing a key can break lookup

Your `age` and `firstName` fields are used in both `equals()` and
`hashCode()`. They can also be changed through setters.

Consider:

``` java
Person p = new Person(10, "Jim", "Tyson");
map.put(p, true);

p.setAge(20); // changes a hash/equality field

System.out.println(map.get(p)); // may return null
```

The object may remain in the bucket selected using its old hash, while a
later lookup searches using its new hash. The map may no longer find it
as expected.

**Best practice:** use immutable keys, or at least never mutate fields
used by `equals()` and `hashCode()` while the key is in a hash-based
collection.

## 10. Important implementation details

-   `HashMap` permits one `null` key and multiple `null` values.
-   It does not guarantee iteration order.
-   Average `put()` and `get()` are generally `O(1)` under reasonable
    hash distribution.
-   Heavy collisions can make operations slower; tree bins help with
    some collision-heavy cases.
-   The table grows when its capacity/load-factor threshold is exceeded.
-   The default load factor is `0.75`.
-   `HashMap` is not synchronized for concurrent structural
    modification. Use an appropriate concurrent collection or
    synchronization when required.
-   `HashMap` uses the key's hash to select a bucket; it does not use
    the value's hash for key lookup.

## 11. Interview-ready explanation

### 30-second answer

> Java `HashMap` stores key-value pairs in a bucket array. When we call
> `put()`, it computes the key's hash code and uses it to identify a
> bucket. It then checks whether an equal key already exists in that
> bucket. If an equal key exists, the value is replaced; otherwise, a
> new entry is inserted. When we call `get()`, it computes the hash
> again, searches the corresponding bucket, checks key equality, and
> returns the value. Java's `HashMap` handles collisions using linked
> nodes and, in suitable cases, tree bins rather than open-addressing
> probing. Correct implementations of `equals()` and `hashCode()` are
> essential.

### Explain your example in an interview

> In my example, `p1` and `p2` are different object references, but my
> `equals()` method compares only `age` and `firstName`. Both objects
> have age 10 and first name Jim, so they are equal according to that
> method. My `hashCode()` uses the same fields, so they produce equal
> hash codes. After `map.put(p2, false)`, calling `map.put(p1, true)`
> finds an equal key and updates its value instead of creating a second
> entry. The map size is 1, and both `map.get(p1)` and `map.get(p2)`
> return `true`.

### If the interviewer asks, "Why do we need both methods?"

> `hashCode()` narrows the search to a bucket. `equals()` distinguishes
> equal keys from unequal keys that may share a bucket. Equal objects
> must have equal hash codes, but equal hash codes do not guarantee
> equality.

## 12. Common interview questions and short answers

1.  **What is a `HashMap`?**\
    A map that stores key-value pairs and uses hashing for efficient key
    lookup.

2.  **How does `put()` work?**\
    It hashes the key, locates a bucket, checks for an equal existing
    key, then replaces the value or inserts a new entry.

3.  **How does `get()` work?**\
    It hashes the query key, locates the bucket, compares candidate
    keys, and returns the matching value or `null`.

4.  **What is a hash collision?**\
    Two keys map to the same bucket. They may have identical hash codes
    or different hash codes that map to the same bucket.

5.  **Can two unequal objects have the same hash code?**\
    Yes. That is allowed and is a collision when they map to the same
    bucket.

6.  **Can two equal objects have different hash codes?**\
    No. That violates the `equals()`/`hashCode()` contract.

7.  **What if `equals()` is overridden but `hashCode()` is not?**\
    Equal objects may have different hash codes, causing incorrect
    lookup or duplicate logical keys in a `HashMap`.

8.  **What happens when an equal key is inserted with a different
    value?**\
    The existing mapping's value is replaced.

9.  **Does `HashMap` use chaining or probing?**\
    Standard Java `HashMap` uses bucket-based nodes with linked chains
    and can use tree bins for heavily populated buckets. It does not
    normally use open addressing.

10. **What is the average time complexity of `get()` and `put()`?**\
    Usually `O(1)` under reasonable hash distribution. Collisions can
    make operations slower.

11. **What happens if a key's hash-related fields change after
    insertion?**\
    The map may not find the entry using a later lookup. Prefer
    immutable keys.

12. **Can `HashMap` have a null key?**\
    Yes, one null key and multiple null values.

13. **Is `HashMap` thread-safe?**\
    No, not by itself.

14. **Does `HashMap` preserve insertion order?**\
    No. Use `LinkedHashMap` if insertion/access order is required.

15. **What happens when two different keys collide?**\
    The map checks equality. If they are unequal, both can be stored in
    the same bucket.

16. **Why is `lastName` ignored in your example?**\
    Because neither `equals()` nor `hashCode()` includes it. Therefore,
    two people with matching age and first name are treated as the same
    logical key.

17. **What is the load factor?**\
    A threshold used to decide when the internal table should grow. The
    default is `0.75`.

18. **What is the difference between `==` and `equals()`?**\
    For object references, `==` checks identity; `equals()` checks
    logical equality as defined by the class.

19. **Does `get()` need the same object reference used by `put()`?**\
    No. An equal key with a consistent hash code can retrieve the value.

20. **Why can tree bins help?**\
    They can reduce lookup cost in heavily collided buckets compared
    with a long linked chain, subject to implementation details.

## 13. Small practice exercises

Try to predict the map size and lookup result before running each
snippet.

### Exercise 1

``` java
map.put(p1, true);
map.put(p2, false);
System.out.println(map.size());
System.out.println(map.get(p1));
```

**Expected:** size `1`, lookup `false`.

### Exercise 2

Create `p3` with age `10`, first name `"Sam"`, last name `"Tyson"`.
Insert `p1` and `p3`.

**Think about:** Are they equal under your current `equals()`? Does the
last name matter?

### Exercise 3

Insert a `Person`, then change its age using `setAge()`, and try to
retrieve it.

**Think about:** Why is mutating a key dangerous?

### Exercise 4

Make `equals()` compare `age`, `firstName`, and `lastName`. Update
`hashCode()` to use those same three fields.

**Think about:** How does this change the result for `p1` and `p2`?

## 14. Final mental model

``` mermaid
flowchart TD
    A["put(key, value) or get(key)"] --> B["hashCode()"]
    B --> C["Choose bucket"]
    C --> D["Check entries in bucket"]
    D --> E{"Equal key found?"}
    E -- "put: yes" --> F["Replace value"]
    E -- "put: no" --> G["Insert entry"]
    E -- "get: yes" --> H["Return value"]
    E -- "get: no" --> I["Return null"]
```

Remember the sequence:

**Hash to locate. Equality to identify. `put()` inserts or updates.
`get()` retrieves.**

That is the foundation of Java `HashMap`.
