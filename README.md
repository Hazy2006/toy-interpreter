# Toy Language Interpreter

A Java interpreter for a small imperative toy language, built step by step across
the Advanced Programming Methods (MAP) lab at Babeș-Bolyai University.

## Features
- **Types & values:** int, bool, string, reference (`Ref`)
- **Statements:** variable declaration, assignment, if, while, print, compound, fork
- **Expressions:** arithmetic, logical, relational, heap reading (`rH`)
- **File I/O:** `openRFile`, `readFile`, `closeRFile`, backed by a file table
- **Heap:** allocation (`new`), read (`rH`), write (`wH`), garbage collection
- **Multithreading:** `fork` creates a new program state with its own execution
  stack and a copy of the symbol table, while the heap, file table and output are
  shared. An `ExecutorService` runs one step of every program state in parallel
  each round. The shared ADTs are thread-safe.
- **Logging:** every program state is written to a log file after each step
- **Tests:** ADTs, types/values, expressions, heap statements, the scheduler, and
  edge cases such as `oneStep` on an empty stack

## Architecture
- `model` – ADTs (stack, dictionary, list, heap, file table), types, values,
  expressions, statements, `PrgState`
- `repository` – list of program states + log file
- `controller` – scheduler that runs all program states with an `ExecutorService`
- `view` – text command menu with example programs
- `exceptions` – interpreter-specific exceptions

## Running
​```bash
./gradlew run
​```
Choose an example from the menu. The execution log goes to the file you specify.

## Testing
​```bash
./gradlew test
​```

## Development history
| Stage | What was added |
|---|---|
| A1 | ADTs, int/bool types, expressions, exceptions |
| A2 | Repository, controller, text menu, examples |
| A3 | Strings, relational expressions, file table and file statements, logging |
| A4 | Reference type, heap statements, while, garbage collector |
| A5 | Program-state IDs, fork, thread-safe ADTs, parallel scheduler |
