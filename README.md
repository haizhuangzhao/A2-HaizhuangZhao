# A2 - Theme Park Attraction & Visitor Management System

PROG2004 Object Oriented Programming - Assessment 2

## Project Structure

```
src/
├── AssignmentTwo.java   # Entry point; main method segmented into 8 logical parts
├── Person.java          # Abstract base class: person (ID / name / age)
├── Staff.java           # Staff member
├── Visitor.java         # Visitor (Comparable for age ordering)
├── Inspectable.java     # Inspectable contract (inspect / close / reopen / record result)
├── Attraction.java      # Abstract base class: shared attraction state and behaviour
├── Ride.java            # Ride (runs only when someone is waiting)
├── Show.java            # Show (runs even to an empty house)
├── Toilet.java          # Toilet (inspectable but not an attraction)
├── Park.java            # Park management (HashMap lookup + HashSet dedup)
└── ParkIO.java          # Backup / restore (CSV file + graceful error recovery)
```

## Design Decisions

### The four pillars of OOP in this codebase

| Pillar | Where | Why |
|--------|-------|-----|
| **Encapsulation** | `Person` / `Attraction` fields are `private final`, exposed via validating constructors and read-only getters | External code can read state but can never put an object into an invalid state (e.g. negative age, blank ID) |
| **Inheritance** | `Person → Staff/Visitor`, `Attraction → Ride/Show` | Shared state (queue, history, cycle count) is written once; subclasses supply only the differences |
| **Polymorphism** | `Attraction` abstract method `canRunCycle()`, implemented differently by `Ride` and `Show` | Shared running machinery, but each kind supplies its own rule for whether a cycle may run |
| **Abstraction** | `Attraction` and `Person` are `abstract`; `Inspectable` is an interface | Prevents creating a meaningless "generic attraction/person", and links unrelated types via a contract |

### Choice of collections

- **`ArrayDeque` (queue)** — the waiting line. FIFO ordering with no fixed capacity, exactly matching "served in arrival order".
- **`ArrayList`** — the visit history. Allows the same visitor to appear more than once (multiple rides), and supports ordered traversal and sorting.
- **`HashMap`** — `Park` stores attractions keyed by ID for O(1) direct lookup instead of scanning.
- **`HashSet`** — counts distinct visitors across the day; the same visitor (equal by ID) is only ever counted once.

### `equals` / `hashCode` / `compareTo` design

`Visitor` defines equality (`equals` / `hashCode`) by **ID**, so `HashSet` and `contains` recognise "the same visitor". It also implements `Comparable<Visitor>` to order by **age**, satisfying the age-ordering requirement of Parts 1 and 4. The second ordering (name + age) is implemented with a separate `Comparator`, fully independent of the age ordering.

### Fault-tolerant file I/O (Part 7)

- A single CSV file, one record per line, comma-separated, with four record types: `ATTR` / `OP` / `WAIT` / `HIST`.
- `try-with-resources` guarantees the file is always closed.
- A missing file, a malformed line, or a bad value (invalid number, illegal ID) is caught and skipped, so one bad line never costs the rest of the park's data. `IllegalArgumentException` provides the unified fallback.

### Concurrency (Part 8)

- `ExecutorService` (fixed thread pool) + `submit(Runnable)` run attractions concurrently; `awaitTermination` waits for all to finish.
- The park-wide total is maintained with `AtomicInteger`, so the count stays correct even when multiple attractions update it simultaneously.
- Two attractions each run 3 cycles, serving 10 visitors in total, verifying the concurrency.

## Running

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out AssignmentTwo
```

## Submission Checklist

- [x] Project named `A2-HaizhuangZhao`
- [x] Committed regularly to GitHub with descriptive messages
- [ ] WakaTime time tracking
- [ ] Record a <=5 minute video explaining the four pillars + collection choices, uploaded to SCU OneDrive
