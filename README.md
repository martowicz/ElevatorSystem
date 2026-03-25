# Elevator System Simulator 🏢

This project implements an elevator control system simulation. Below is an overview of the architecture, algorithms, and the specific software engineering areas focused on during development.

## ⚙️ Routing Algorithm: FCFS vs. LOOK

The assignment suggested FCFS (First-Come, First-Serve) as a baseline. However, FCFS can lead to inefficient travel patterns (e.g., an elevator serving floors in the order `[10, 2, 9, 3]` travels up and down repeatedly). 

To optimize travel distance, this system implements a variation of the **LOOK disk scheduling algorithm**.
* **Implementation & Performance:** The elevator uses a **`TreeSet<Integer>`** to store its destinations. Under the hood, Java's `TreeSet` is backed by a **Red-Black Tree** (a self-balancing Binary Search Tree). This guarantees that inserting new requests, preventing duplicates, and finding the next floor to visit are all executed with **$O(\log n)$** time complexity, ensuring fast lookups and highly efficient routing even under heavy load.
* **Behavior:** When passengers request floors `[10, 9, 3]` while the elevator is moving UP from floor 2, the `TreeSet` inherently sorts the requests. The elevator sweeps the building in its current direction, stopping at 3, 9, and 10, before changing direction to handle remaining requests. `TreeSet` also eliminates duplicates, so if many passengers are waiting on the same floor, the elevator stops there only once.

## 💡 API Design Decision: `pickup(floor, direction)` vs `Request(pickup, destination)`
The original prompt suggested a `pickup` method accepting the floor and a generalized direction (positive/negative). I explicitly modified this API to accept both the `pickup_floor` and the exact `destination_floor` upfront. 

This approach models a modern destination control system found in new buildings. The user inputs their target floor at the hall panel *before* entering the elevator. This gives the passenger immediate certainty that the system has registered their specific stop, completely eliminating the need to interact with an in-car control panel once inside.

## 🧠 Dispatcher Logic (`ElevatorSystem`)

The central dispatcher assigns incoming hall calls to the elevators based on multiple criteria, not just absolute physical distance:

* **Direction Penalty:** The assignment logic evaluates the elevator's current vector of movement. An idle elevator further away may be preferred over a closer elevator that is currently moving away from the requested floor.
* **Request Merging:** If multiple hall calls are made from the same floor simultaneously, the dispatcher merges them. This prevents assigning multiple idle elevators to a single pickup location.

## 🎯 Testing & Edge Cases

As encouraged by the assignment, a specific area of focus was chosen: **System Resilience and Testing**. The system logic is covered by JUnit 5 tests, structured to document the expected behavior clearly.

**JUnit 5 Features Used:**
* **`@Nested`:** Test classes are logically grouped (e.g., `MovementAndRoutingSimulations`, `InputValidationTests`) to provide a structured overview of verified behaviors.
* **`@ParameterizedTest`:** Used with `@CsvSource` to validate system responses against various boundary values and invalid inputs concisely.

**Key Scenarios Verified:**
1. **Redundant Requests:** If a passenger requests the floor they are currently on, the state machine recognizes it and maintains a `STANDING_STILL` status without activating movement.
2. **In-Flight Assignments:** The dispatcher can assign new hall calls to moving elevators if the new request aligns with their current path and direction.
3. **Input Validation:** The system enforces limits based on the building size. Requests for non-existent floors throw a custom `InvalidFloorException`.

*Note on Simplification:* The system uses a single-button hall call model. Consequently, an elevator traveling upwards may pick up a passenger intending to go downwards. While this affects individual wait times, the overall travel distance of the elevator remains mathematically equivalent to picking them up on the return trip.

## 💻 Tech Stack
* **Java 21** (Core Java, no external frameworks)
* **JUnit 5**

---
### 🕹️ Interactive CLI (Manual Interaction)
The application includes a console interface for manual, step-by-step interaction.

1. Clone the repository and compile.
2. Run the `Main` class.
3. Follow the CLI prompts to initialize the building size and interact:
   * `[Enter]` - Advance simulation by one step
   * `[n]` - Add a new passenger request dynamically
   * `[q]` - Quit the simulation