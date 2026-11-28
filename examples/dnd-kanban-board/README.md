# Drag-and-Drop Kanban Board

A small JavaFX Kanban board demonstrating a JavaFX-independent task model and native drag-and-drop between workflow columns.

## Features

- Three columns: To do, In progress, and Done.
- Add, rename, and delete tasks.
- Drag tasks between columns; task IDs remain stable as they move.
- Use a keyboard-accessible move dialog as an alternative to dragging.
- See a highlighted drop target and confirm before deleting a task.
- Model tests cover movement, renaming, deletion, and title validation.

The board is in-memory only. It does not yet support persistence, custom columns, reordering within a column, or undo/redo.

## Requirements and run

- JDK 17 or newer
- Maven 3.8 or newer

From this directory:

```sh
mvn javafx:run
```

Run model tests with:

```sh
mvn test
```

## Structure

- `KanbanBoard` owns task data and operations independently of JavaFX.
- `KanbanApp` builds the JavaFX interface and connects drag-and-drop events to model operations.
- `kanban.css` contains presentation styles.
