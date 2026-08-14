# Todo App

A small Kotlin Android foundation that supports adding, listing, and deleting todo items.

## Structure

- `TodoItem` is the immutable domain model.
- `TodoRepository` defines the shared storage contract.
- `InMemoryTodoRepository` provides the initial in-memory implementation.
- `MainActivity` renders the add/list/delete UI with Android platform widgets.

Items survive activity recreation (for example, screen rotation), but intentionally do not persist after the app process is closed. A later branch can add database persistence by implementing `TodoRepository`.

## Build and test

```shell
./gradlew test
./gradlew assembleDebug
```
