# Video Script - PROG2004 Assessment 2 (max 5 minutes)

**Speaker:** Haizhuang Zhao
**Project:** Theme Park Attraction & Visitor Management System

约 480 词，语速平稳时约 3.5 分钟，远在 5 分钟限制之内。每段同步标注对应 PPT 页码与需展示的代码位置。

---

## Opening (0:00 - 0:15) — P1 封面

> "Hi, I'm Haizhuang Zhao, and this is my Assessment 2 solution — a theme park
> attraction and visitor management system. It models the staff who run the
> attractions and the visitors who queue for them. I'll walk through the four
> pillars of OOP in my code, then the collections I chose and why."

*(Show P1, then the project structure in the IDE.)*

---

## Section 1 - The Four Pillars (0:15 - 2:15)

### 1. Encapsulation (0:15 - 0:50) — P2

> "First, encapsulation. Fields in `Person` and `Attraction` are `private
> final`, set only through validating constructors, and read through getters.
> There are no setters — so external code can read the data, but can never put
> an object into an invalid state, like a negative age or a blank ID."

*(Show `Person.java` — constructor throwing `IllegalArgumentException`.)*

### 2. Inheritance (0:50 - 1:20) — P3

> "Second, inheritance. `Person` is an abstract base class that `Staff` and
> `Visitor` both extend, so the shared ID, name and age are written only once.
> The same pattern applies to attractions: `Ride` and `Show` extend
> `Attraction`, which holds all the shared machinery — the waiting line, the
> history, the operator and the cycle counter — while each subclass only adds
> what makes it different."

*(Show `Person` → `Staff`/`Visitor`, then `Attraction`.)*

### 3. Polymorphism (1:20 - 1:50) — P4

> "Third, polymorphism. `Attraction` declares an abstract `canRunCycle()`
> method. A `Ride` overrides it to return false when its line is empty, because
> a ride does nothing without riders. A `Show` overrides it to always return
> true, because a performance goes ahead even to an empty house. The shared
> `runCycle()` method calls `canRunCycle()` without ever knowing which kind of
> attraction it is running."

*(Show `Ride.canRunCycle()` vs `Show.canRunCycle()`.)*

### 4. Abstraction (1:50 - 2:15) — P5

> "Finally, abstraction. `Person` and `Attraction` are `abstract`, so nobody
> can create a meaningless 'generic' object that is neither a ride nor a show.
> And the `Inspectable` interface is a contract shared by otherwise unrelated
> types — a `Ride` and a `Toilet`. Both can be inspected through one single
> `Staff.performInspection()` method, even though a toilet has nothing else in
> common with a ride."

*(Show `Inspectable.java` and `Staff.performInspection()`.)*

---

## Section 2 - Collections (2:15 - 3:15)

### 1. ArrayDeque (2:15 - 2:30) — P6

> "For the waiting line I used `ArrayDeque`, a `Queue`. Visitors are served
> strictly first-in, first-out, with no fixed limit on how many can wait —
> which is exactly what a queue models. `LinkedList` would also work, but
> `ArrayDeque` is faster for a pure queue."

*(Show `waitingLine` and `joinLine`/`serveNext`.)*

### 2. ArrayList (2:30 - 2:50) — P6

> "For the visit history, `ArrayList`. The same visitor can legitimately appear
> more than once — having been served on several cycles — so I need a structure
> that allows duplicates and preserves order. I then sort it for the two
> required orderings: by age using the `Comparable` on `Visitor`, and by
> name-then-age using a separate `Comparator`."

*(Show `history` and the two display methods.)*

### 3. HashMap (2:50 - 3:05) — P7

> "`Park` stores its attractions in a `HashMap` keyed by each attraction's
> identifier. This gives constant-time lookup, so `findById` retrieves an
> attraction in one step rather than scanning through every attraction in the
> park."

*(Show `attractions` map and `findById()`.)*

### 4. HashSet (3:05 - 3:15) — P7

> "Finally, `HashSet` counts distinct visitors across the whole day. Because
> `Visitor` defines equality by ID, adding every visitor from every history
> into a set automatically de-duplicates — so a visitor who attended several
> attractions is still counted only once, unlike in the history list where
> duplicates are allowed."

*(Show `countDistinctVisitors()` and `Visitor.equals()`.)*

---

## Closing (3:15 - 3:30) — P8 Summary

> "That's the four pillars and my collection choices. The full code is in my
> GitHub repository — the address is on screen. Thank you."

*(Point to the GitHub address on P8.)*

---

## Recording Tips

- 语速平稳（约 140 词/分钟）；本稿约 480 词，约 3.5 分钟，仍有约 1.5 分钟余量。
- 讲哪个点就把对应文件翻到那一处，代码定位已在每段括号里标出。
- 录 IDE 屏幕（讲代码时）与 PPT（讲设计时）交替，或并排分屏。
- 建议先完整演练一遍，重点熟记类名（Person、Attraction、Ride、Show、Inspectable、Park、ParkIO）。
