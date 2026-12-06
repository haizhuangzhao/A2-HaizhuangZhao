# Video Script - PROG2004 Assessment 2 (max 5 minutes)

**Speaker:** Haizhuang Zhao
**Project:** Theme Park Attraction & Visitor Management System

This script is timed for roughly **4.5 minutes**, leaving a small buffer under
the 5-minute limit. Each section points to the exact place in the code where
the concept appears, so you can show the file on screen as you speak.

---

## Opening (0:00 - 0:20)

> "Hi, I'm Haizhuang Zhao, and this is my solution for PROG2004 Assessment 2 -
> a theme park attraction and visitor management system. In this video I'll
> walk through the four pillars of object-oriented programming as they appear
> in my code, and then explain the collections I chose and why."

*(Show the project structure / README on screen.)*

---

## Section 1 - The Four Pillars of OOP (0:20 - 2:40)

### 1. Encapsulation (0:20 - 0:55)

> "First, encapsulation. Every field in `Person` and `Attraction` is
> `private final`, and the only way to set them is through a constructor that
> validates its arguments. So external code can read an object's data through
> the getters, but it can never put an object into an invalid state - for
> example, a negative age or a blank ID. This is why `Person` throws an
> `IllegalArgumentException` if you try to create one with an empty name."

*(Show `Person.java`, the constructor with the validation checks.)*

### 2. Inheritance (0:55 - 1:30)

> "Second, inheritance. `Person` is an abstract base class, and `Staff` and
> `Visitor` both extend it - so the shared ID, name and age are written once
> and reused. The same pattern appears in `Attraction`, which `Ride` and
> `Show` extend. All the shared machinery - the waiting line, the history, the
> operator, the cycle counter - lives in `Attraction`, and the subclasses only
> add the one thing that makes them different."

*(Show `Person.java` → `Staff.java`/`Visitor.java`, then `Attraction.java`.)*

### 3. Polymorphism (1:30 - 2:05)

> "Third, polymorphism. `Attraction` declares an abstract method called
> `canRunCycle()`. A `Ride` overrides it to return false when the line is
> empty, while a `Show` always returns true, because a performance goes ahead
> even to an empty house. The shared `runCycle()` method calls `canRunCycle()`
> without knowing which kind of attraction it is - that decision is deferred
> to the subclass."

*(Show `Attraction.canRunCycle()`, then `Ride.canRunCycle()` vs
`Show.canRunCycle()`.)*

### 4. Abstraction (2:05 - 2:40)

> "Finally, abstraction. Two things demonstrate this. First, `Person` and
> `Attraction` are both `abstract`, so nobody can instantiate a meaningless
> 'generic person' or 'generic attraction'. Second, the `Inspectable`
> interface defines a contract - close, open, record a result, report status -
> that is shared by completely unrelated types. A `Ride` needs to be
> inspected for safety, but so does a `Toilet`, and a toilet is not an
> attraction at all. Because they both implement `Inspectable`, a single
> `Staff.performInspection()` method can inspect either one."

*(Show `Inspectable.java` and `Staff.performInspection()`.)*

---

## Section 2 - Collections (2:40 - 4:20)

> "Now let me explain the collections I used, and why each one is the right
> fit."

### 1. ArrayDeque for the waiting line (2:40 - 3:05)

> "For the waiting line, I used `ArrayDeque`, which implements `Queue`.
> Visitors are served strictly in the order they arrive - first in, first out
> - and there's no fixed limit on how many can wait. A queue models exactly
> that behaviour: `offer` adds to the back, `poll` removes from the front. A
> `List` would also keep order, but it doesn't express the FIFO intent, and I
> would have to remove from index zero manually."

*(Show `Attraction.java`, the `waitingLine` field and `joinLine`/`serveNext`.)*

### 2. ArrayList for the visit history (3:05 - 3:30)

> "For the visit history I used `ArrayList`. Unlike the queue, the same
> visitor can legitimately appear more than once here - a visitor who rides
> the same attraction on several cycles. A list allows duplicates and preserves
> insertion order, and I can sort it on demand for the two required orderings:
> by age, and by name then age."

*(Show `Attraction.java`, the `history` field and the two display methods.)*

### 3. HashMap for park lookup (3:30 - 3:55)

> "The `Park` class stores attractions in a `HashMap`, keyed by their
> identifier. This gives constant-time lookup by ID - the park never has to
> scan through every attraction to find one. That directly satisfies the
> requirement to 'retrieve any attraction directly by its identifier'."

*(Show `Park.java`, the `attractions` map and `findById()`.)*

### 4. HashSet for distinct visitors (3:55 - 4:20)

> "Finally, `HashSet` counts distinct visitors across the whole day. Because
> `Visitor` defines equality by ID, adding every visitor from every history
> into a `HashSet` automatically de-duplicates them - a visitor who attended
> several attractions is only counted once. This is different from the
> history list, where duplicates are allowed."

*(Show `Park.java`, `countDistinctVisitors()` and `Visitor.equals()`.)*

---

## Closing (4:20 - 4:30)

> "That's the four pillars of OOP and the collection choices behind my
> solution. The full code is in the GitHub repository linked in my
> submission. Thank you."

---

## Recording Tips

- Speak at a calm, steady pace (~140 words/minute). The script above is about
  620 words, which lands comfortably under 5 minutes.
- Rehearse once or twice before recording so you don't stumble on class names.
- Keep the relevant file open and scroll to the method as you mention it.
- Record your screen with the IDE, not just the terminal output.
