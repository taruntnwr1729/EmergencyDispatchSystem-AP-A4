# Emergency Response Control Centre — Concurrent Simulation Extension

A Java Swing and AWT desktop application for managing emergency incidents, dispatching response units polymorphically, and simulating concurrent background incident handling using Java threads.

## 1. Student Information

- **Student Name:** Tarun Tanwar
- **Roll Number:** 2025514
- **Course:** CSE 201 — Advanced Programming (Assignment 4)

## 2. Command-Line Compilation

From the extracted project directory containing the `.java` source files, compile using the standard JDK:

```bash
javac *.java
```

*(Alternatively, `make` compiles all `.java` sources with `javac -g`.)*

## 3. Command-Line Execution

Launch the Swing GUI application:

```bash
java Main
```

Optional command-line tools preserved from earlier assignments:

```bash
java ConsoleMain
java TestSuite
```

## 4. Package and Working-Directory Information

- **Package Structure:** All classes use the default (unnamed) package at the root of the project directory.
- **Working Directory:** Run `java Main` from the root project directory where the sample CSV state files (`demo_state_units.csv`, `demo_state_incidents.csv`, `sample_state_units.csv`, `sample_state_incidents.csv`, `sample_units.csv`, `sample_incidents.csv`) reside so **File -> Load** and **File -> Save** can locate them via relative paths.

## 5. `Runnable` Implementation Class

- **Class Name:** `IncidentResponseTask` (`IncidentResponseTask.java`), implementing `java.lang.Runnable`.

## 6. Behaviour Inside `IncidentResponseTask.run()`

When a worker `Thread` starts `IncidentResponseTask`, `run()` performs four steps in sequence:

1. **Notify Start on EDT:** Uses `SwingUtilities.invokeLater(...)` to log that response simulation has begun and the incident is being handled.
2. **Simulate Handling Delay:** Calls `Thread.sleep(delayMillis)` on the background worker thread so the Swing Event Dispatch Thread (EDT) stays completely responsive.
3. **Resolve Incident in Shared Model:** Calls `manager.resolveIncident(incidentId)` to reuse the existing Assignment 2/3 resolution logic (consuming unit resources, updating distance travelled, releasing the unit back to available, incrementing completed incidents, and setting the incident status to `RESOLVED`).
4. **Clean Up & Refresh GUI on EDT:** In a `finally` block, unregisters `incidentId` from the active simulations set (`manager.endResponseSimulation(incidentId)`) and schedules a Swing UI refresh (`StatusPanel` repaint, active-simulations indicator update, and updated unit/incident listing) via `SwingUtilities.invokeLater(...)`.

## 7. How a Response Simulation Is Started

1. The user first dispatches an `OPEN` incident using **Dispatch Incident**, which invokes `DispatchManager.dispatchBestUnit(incidentId)` on the EDT and transitions the incident to `ASSIGNED` while marking the selected response unit unavailable.
2. The user then enters that `ASSIGNED` incident ID in the **Dispatch** panel and clicks **Start Response**.
3. `AppController.startResponseSimulation()` calls `model.beginResponseSimulation(id)` to verify the incident exists, is in `ASSIGNED` status, and is not already running a simulation, then creates `new IncidentResponseTask(...)`, wraps it in `new Thread(task, "IncidentResponse-" + id)`, and starts it with `thread.start()` (never calling `task.run()` directly).

## 8. Simulated Delay Rule

The delay duration is calculated deterministically from the incident's existing `severity` property (`1` to `5`):

```text
delayMillis = 3000 + (severity * 1000) ms
```

This produces delays between **4.0 seconds** (severity 1) and **8.0 seconds** (severity 5)—long enough to start multiple overlapping simulations and interact with the GUI while tasks are sleeping.

## 9. Synchronization Design and Rationale

Focused `synchronized` methods are used on `DispatchManager` (the shared mutable model) rather than synchronizing every method in the codebase:

- **`dispatchBestUnit(String)` & `resolveIncident(String)`:** Both perform compound state transitions across `units` and `incidents` (checking availability/resources, updating assignment IDs, modifying unit availability, consuming fuel/water/supplies/battery, updating distance, and changing incident status). Synchronizing both prevents a background thread resolving one incident from interleaving mid-dispatch or leaving a unit/incident in a half-updated state.
- **`beginResponseSimulation(String)` & `endResponseSimulation(String)`:** Atomically check incident status and update `activeSimulations` so duplicate threads cannot be launched for the same incident.
- **Query/Snapshot & Persistence Methods (`getAvailableUnits`, `getIncidentsByStatus`, `getAllUnitsSnapshot`, `getAllIncidentsSnapshot`, `generateReport`, `saveState`, `loadState`):** Synchronized on `DispatchManager` so live GUI repaints (`StatusPanel`) and report generation always read a consistent snapshot even while background threads complete.

## 10. Preventing Duplicate Simulations for the Same Incident

`DispatchManager` maintains `private final HashSet<String> activeSimulations`. Inside the `synchronized` method `beginResponseSimulation(incidentId)`, if `activeSimulations.contains(id)` is true, an `InvalidOperationException` is thrown immediately before any `Thread` is created. The ID is removed only inside the task's `finally` block via `endResponseSimulation(id)`.

## 11. Updating the Swing GUI From Background Threads

`IncidentResponseTask` never mutates Swing or AWT components directly from the background thread. Every status log message, completion notice, and `StatusPanel` repaint is queued onto the Swing Event Dispatch Thread using `SwingUtilities.invokeLater(...)`.

## 12. `InterruptedException` Handling

Inside `IncidentResponseTask.run()`, `InterruptedException` caught from `Thread.sleep(delayMillis)` is handled explicitly:

1. Restores the thread's interrupted status via `Thread.currentThread().interrupt()`.
2. Leaves the incident in its `ASSIGNED` state (does not mark it `RESOLVED`).
3. Logs an informative message on the EDT via `SwingUtilities.invokeLater(...)`, unregisters the incident in `finally`, and refreshes the GUI without crashing the application.

## 13. Save/Load Policy While Threads Are Active

**Save and Load are blocked while any response simulation thread is active.** Both `AppController` (`saveFromMenu`/`loadFromMenu`) and `DispatchManager` (`saveState`/`loadState`) check `hasActiveSimulations()` and reject the operation with an informative error listing the active incident IDs. This prevents saving transient in-flight state or replacing model collections underneath a running worker thread.

## 14. Instructions for Reproducing the Two-Concurrent-Response Test

1. Compile and launch the GUI:
   ```bash
   javac *.java
   java Main
   ```
2. Open **File -> Load**, select/type `demo_state`, and click **OK** (loads 12 units and 16 incidents, including `U07` Heavy Fire Engine, `U08` Rapid Response Ambulance, `OPEN` fire incident `I07`, and `OPEN` medical incident `I08`).
3. Dispatch the first incident: type `I07` into **Incident ID** and click **Dispatch Incident** (`I07` becomes `ASSIGNED` to `U07`; `U07` becomes unavailable).
4. Dispatch the second incident: type `I08` into **Incident ID** and click **Dispatch Incident** (`I08` becomes `ASSIGNED` to `U08`; `U08` becomes unavailable).
5. Start the first background simulation: type `I07` and click **Start Response** (an 8.0 s simulation starts; the bottom bar displays `Active simulations: I07`).
6. Before `I07` finishes, type `I08` and click **Start Response** (an 8.0 s simulation starts concurrently; the bottom bar displays `Active simulations: I07, I08`).
7. While both simulations are running, click **All Units** or **System Report** to verify the Swing GUI remains completely responsive.
8. Once both threads complete (~8 seconds), verify in the output log and `StatusPanel` that `I07` and `I08` are `RESOLVED`, `U07` and `U08` are `available=true` with updated distances, resources, and `completed=1`, and `Active simulations: none` is displayed.

---

**Tarun Tanwar | 2025514 | IIIT Delhi**
# EmergencyDispatchSystem-AP-A4
