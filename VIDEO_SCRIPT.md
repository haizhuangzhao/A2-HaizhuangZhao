# Video Script - PROG2004 Assessment 2 (max 5 minutes)

**Speaker:** Haizhuang Zhao
**Project:** Theme Park Attraction & Visitor Management System

约 450 词,语速平稳时约 3 分钟,远在 5 分钟限制之内。

---

## Opening (0:00)

> "Hi, I'm Haizhuang Zhao, and this is my Assessment 2 solution - a theme park
> attraction and visitor management system. I'll walk through the four pillars
> of OOP in my code, then the collections I chose and why."

*(Show the project structure.)*

---

## Section 1 - The Four Pillars (0:10 - 1:50)

### 1. Encapsulation

> "First, encapsulation. Fields in `Person` and `Attraction` are `private
> final`, set only through validating constructors. External code can read via
> getters, but can never create an invalid state - like a negative age or
> blank ID."

*(Show `Person.java` constructor validation.)*

### 2. Inheritance

> "Second, inheritance. `Person` is an abstract base class that `Staff` and
> `Visitor` extend, so the shared ID, name and age are written once. Same
> pattern: `Ride` and `Show` extend `Attraction`, which holds all the shared
> machinery - line, history, operator, cycle counter - while subclasses only
> add their differences."

*(Show `Person` → `Staff`/`Visitor`, then `Attraction`.)*

### 3. Polymorphism

> "Third, polymorphism. `Attraction` declares an abstract `canRunCycle()`. A
> `Ride` overrides it to return false when the line is empty; a `Show` always
> returns true, since a performance runs even to an empty house. `runCycle()`
> calls it without knowing which kind of attraction it is."

*(Show `Ride.canRunCycle()` vs `Show.canRunCycle()`.)*

### 4. Abstraction

> "Finally, abstraction. `Person` and `Attraction` are `abstract`, so no
> meaningless 'generic' object can be created. And the `Inspectable` interface
> is a contract shared by unrelated types - a `Ride` and a `Toilet`. Both can
> be inspected by one `Staff.performInspection()` method."

*(Show `Inspectable.java` and `Staff.performInspection()`.)*

---

## Section 2 - Collections (1:50 - 3:00)

### 1. ArrayDeque (waiting line)

> "For the waiting line I used `ArrayDeque`, a `Queue`. Visitors are served
> first-in, first-out with no fixed limit - exactly what a queue models."

*(Show `waitingLine` and `joinLine`/`serveNext`.)*

### 2. ArrayList (visit history)

> "For history, `ArrayList`. The same visitor can appear more than once, a
> list allows duplicates and preserves order, and I sort it for the two
> required orderings - by age, and by name then age."

*(Show `history` and the two display methods.)*

### 3. HashMap (park lookup)

> "`Park` stores attractions in a `HashMap` keyed by ID, giving constant-time
> lookup - no scanning through every attraction."

*(Show `attractions` map and `findById()`.)*

### 4. HashSet (distinct visitors)

> "`HashSet` counts distinct visitors. Since `Visitor` defines equality by ID,
> adding every history into a set auto-deduplicates - a multi-visit visitor
> counts once, unlike the history list where duplicates are allowed."

*(Show `countDistinctVisitors()` and `Visitor.equals()`.)*

---

## Closing (3:00)

> "That's the four pillars and my collection choices. The full code is in my
> GitHub repository. Thank you."

---

## Recording Tips

- 语速平稳(~140 词/分钟);本稿约 450 词,约 3 分钟,余量充足。
- 录前练一遍,熟记类名。
- 讲哪个方法就把对应文件翻到那一处。
- 录 IDE 屏幕,不要只录终端输出。
