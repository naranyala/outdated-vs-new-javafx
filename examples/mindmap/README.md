# Minimal JavaFX Mind Map

A small desktop example for creating and arranging a mind map. It demonstrates a JavaFX scene graph, layout panes, JavaFX properties, CSS, event handling, and a modular Maven setup.

## Features

- Starts with a **Main idea** node.
- Add topics connected to the main idea.
- Add child ideas connected to the selected node.
- Add sibling topics next to the selected node.
- Delete a selected node and its descendants (the root is protected).
- Drag nodes to arrange the map; connections follow automatically.
- Double-click a node to rename it.
- Use **Ctrl+Enter** to add a child, **Ctrl+Shift+Enter** to add a sibling, **F2** to rename, and **Delete** to remove the selected branch.
- Focus a node and use **Up/Down** to navigate to its parent/first child, **Left/Right** to move between siblings, and **Alt+arrows** to move it (hold **Shift** for larger steps).

This is intentionally a bare-minimum in-memory example: it does not yet save/load maps, zoom/pan, provide robust automatic layout for dense maps, or support undo/redo.

## Requirements and run

- JDK 17 or newer
- Maven 3.8 or newer

From this directory:

```sh
mvn javafx:run
```

JavaFX artifacts are resolved through Maven for the current platform. If the command fails, check that Maven is using the intended JDK (`mvn -version`) and consult the OpenJFX setup guide for your OS.

## Project structure

```text
pom.xml
src/main/java/module-info.java
src/main/java/com/example/mindmap/MindMapApp.java
src/main/resources/mindmap.css
```

The application is kept in one Java source file so it is easy to explore. A natural next refactor would separate the mind-map model, view, and persistence layer.
