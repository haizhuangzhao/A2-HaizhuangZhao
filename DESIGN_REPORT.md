# Design Report

**Assessment 2 - Theme Park Attraction & Visitor Management System**
PROG2004 Object Oriented Programming
**Author:** Haizhuang Zhao

---

## 1. Overview

This project models the backbone of a theme park attraction and visitor
management system in Java. It tracks two kinds of people - staff and visitors -
alongside a collection of attractions (rides and shows) and facilities
(toilets). Visitors join a waiting line, are served in cycles, and have their
visits recorded; the whole park can be backed up to and restored from a text
file, and multiple attractions can run concurrently. There is no user
interface: every state-changing method prints a clear message, so the console
output is the only window into the running system.

The submission is organised around the assessment's eight parts, each of which
is demonstrated independently in the `main` method.

---

## 2. Class Architecture

```
Person (abstract)
├── Staff
└── Visitor (implements Comparable<Visitor>)

Inspectable (interface)
├── Attraction (abstract, implements Inspectable)
│   ├── Ride
│   └── Show
└── Toilet

Park      (manages the collection of attractions)
ParkIO    (backup and restore)
AssignmentTwo (entry point / simulation)
```

### 2.1 People

- **`Person`** is `abstract`: a "generic person" with no role is meaningless
  in the domain. It holds the shared `id` (digits only), `name`, and `age`,
  all `private final` with validating constructors.
- **`Staff`** adds a job title and full-time/part-time status, plus a
  convenience constructor with a default title.
- **`Visitor`** adds a loyalty tier and ticket type, implements
  `Comparable<Visitor>` for age ordering, and defines `equals`/`hashCode` by
  ID so the same person is recognised across collections.

### 2.2 Attractions and inspection

- **`Attraction`** is `abstract` and holds all shared machinery: an
  identifier, name, capacity, waiting line, served history, operator, cycle
  count, and closed/inspection state. The single point of variation is the
  abstract `canRunCycle()` method.
- **`Ride`** overrides `canRunCycle()` to return `false` when the line is
  empty; **`Show`** always returns `true` so a performance goes ahead even to
  an empty house.
- **`Inspectable`** is an interface capturing what every inspectable thing must
  do (close, open, record a result, report status). A `Toilet` implements it
  directly despite sharing no ancestor with `Ride`, allowing a single
  `Staff.performInspection()` method to inspect either.

---

## 3. Collections and Rationale

| Collection | Used for | Why it fits |
|------------|----------|-------------|
| `ArrayDeque` (as `Queue`) | Waiting line | FIFO order with no fixed cap, exactly matching "served in arrival order" |
| `ArrayList` | Visit history | Allows duplicates (a visitor may ride multiple cycles) and supports on-demand sorting |
| `HashMap` | Park lookup by ID | Constant-time `get` by key - no scanning |
| `HashSet` | Distinct visitor count | Uniqueness by `equals`/`hashCode`, so a multi-visit visitor counts once |

The distinction between the history (`ArrayList`, duplicates allowed) and the
distinct count (`HashSet`, duplicates removed) is deliberate: the same visitor
may legitimately be served several times, but must only be counted once
park-wide.

---

## 4. Equality, Ordering and Identity

`Visitor` defines equality by **ID only**, expressed through `equals` and
`hashCode`. This is what lets `HashSet` and `contains` recognise the same
person across the park and the history. Age ordering is provided by
`compareTo`; the second required ordering (name, then age) is implemented as a
separate `Comparator`, independent of the age ordering.

---

## 5. File I/O and Error Recovery (Part 7)

`ParkIO` persists the park as a single CSV file with four record types
(`ATTR`, `OP`, `WAIT`, `HIST`), one record per line. All file access uses
try-with-resources so resources are always closed. A missing file, an
unreadable file, or a malformed line (bad number, illegal ID, unknown record)
is caught and skipped rather than crashing the program - a single bad line
never costs the rest of the park's data. `IllegalArgumentException` provides a
unified fallback across constructors and parsing.

---

## 6. Concurrency (Part 8)

Attractions run concurrently via an `ExecutorService` fixed thread pool, and
the main program waits with `awaitTermination` before reporting the final
tally. The park-wide total is maintained in an `AtomicInteger`, updated
through a `Park.recordServed(int)` method so callers never touch the internal
concurrency structure. Because updates are atomic, the final count is correct
even when several attractions update it simultaneously.

---

## 7. How the Eight Parts Map to the Code

| Part | Requirement | Implementation |
|------|-------------|----------------|
| 1 | Model people | `Person`, `Staff`, `Visitor` |
| 2 | Model attractions & inspection | `Attraction`, `Ride`, `Show`, `Inspectable`, `Toilet` |
| 3 | Waiting line | `ArrayDeque` in `Attraction` (`joinLine`, `serveNext`, `displayLine`) |
| 4 | Visit history | `ArrayList` in `Attraction` (`recordVisit`, `hasServed`, two orderings) |
| 5 | Operate an attraction | `runCycle()` with per-kind `canRunCycle()` |
| 6 | Manage the park | `Park` (`HashMap` lookup, seat counts, distinct visitors) |
| 7 | Backup & restore | `ParkIO` (`save` / `load` with graceful recovery) |
| 8 | Run concurrently | `ExecutorService` + `AtomicInteger` in `part8Concurrent()` |
