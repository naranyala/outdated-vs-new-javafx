# JavaFX Desktop Development: Legacy vs. Modern Java

This repository explores how the same desktop GUI can be implemented in an older, tightly coupled style and a modern, maintainable style using Java and JavaFX. It is intended as a practical comparison: understand the trade-offs, then choose the simplest approach that fits the application.

> **Modern does not mean complicated.** A small utility may be best as one Java class. FXML, dependency injection, a view-model layer, and modules are tools—not goals in themselves.

## Contents

- [JavaFX basics](#javafx-basics)
- [JavaFX APIs and UI primitives](#javafx-apis-and-ui-primitives)
- [The wrong way and the right way to use JavaFX](#the-wrong-way-and-the-right-way-to-use-javafx)
- [Outdated vs. modern JavaFX: side-by-side comparison](#legacy-and-modern-approaches)
- [Counter example: old-style vs. modern implementation](#counter-example)
- [Modern Java and JavaFX practices](#modern-java-and-javafx-practices)
- [Signal-based reactivity in JavaFX](#signal-based-reactivity-in-javafx)
- [Organizing a desktop application](#organizing-a-desktop-application)
- [Modeling choices for different domains](#modeling-choices-for-different-domains)
- [Layout strategies for different desktop apps](#layout-strategies-for-different-desktop-apps)
- [Graph and canvas layout exploration](#graph-and-canvas-layout-exploration)
- [Geospatial and map-based JavaFX applications](#geospatial-and-map-based-javafx-applications)
- [Understand the main layout panes](#understand-the-main-layout-panes)
- [Navigation and window management](#navigation-and-window-management)
- [Data, persistence, and validation](#data-persistence-and-validation)
- [Errors and logging](#errors-and-logging)
- [Theming and visual design](#theming-and-visual-design)
- [UI design and accessibility](#ui-design-and-accessibility)
- [Concurrency and application lifecycle](#concurrency-and-application-lifecycle)
- [Performance](#performance)
- [Project setup, testing, and distribution](#project-setup-testing-and-distribution)
- [Further experiments](#further-experiments)
- [Refactoring checklist](#refactoring-checklist)
- [Runnable examples](#examples)
- [Repository status and comparison workflow](#repository-status-and-comparison-workflow)
- [What this repository compares](#what-this-repository-compares)

## JavaFX basics

JavaFX is a Java toolkit for desktop user interfaces. A JavaFX application commonly includes:

- A **Stage**, usually a top-level window.
- A **Scene**, which holds the content displayed in a stage.
- A tree of **Nodes**: controls, shapes, images, and layout containers.
- The **JavaFX Application Thread**, which processes UI events and updates the scene graph.

JavaFX includes standard controls, layout panes, CSS styling, observable properties and bindings, FXML, animation, charts, and media APIs. JavaFX is distributed separately from the JDK in current Java releases, so projects declare JavaFX dependencies explicitly.

## JavaFX APIs and UI primitives

An **API** is the set of classes, methods, properties, and contracts a library exposes for application code to use. A **UI primitive** is a small building block—such as a control, layout container, event, or observable property—that can be combined to build an interface. JavaFX provides these building blocks; good application code composes them rather than reimplementing their behavior or depending on toolkit internals.

| Primitive / API area | Common JavaFX types | Use it for |
|---|---|---|
| Application and window lifecycle | `Application`, `Stage`, `Scene` | Starting the app and showing top-level windows |
| Scene graph | `Node`, `Parent`, `Group` | Composing and managing visual elements as a tree |
| Controls | `Button`, `TextField`, `ListView`, `TableView` | Standard interactive input and data presentation |
| Layout | `BorderPane`, `VBox`, `HBox`, `GridPane`, `StackPane` | Arranging content that adapts to available space |
| Geometry and drawing | `Shape`, `Line`, `Canvas`, `GraphicsContext` | Visual primitives, diagrams, and custom rendering |
| State and reactivity | JavaFX properties, `ObservableList`, bindings, listeners | Exposing changes and deriving UI state |
| Input and events | `ActionEvent`, mouse/key events, event handlers | Responding to user actions and input |
| Styling and view markup | JavaFX CSS, FXML | Separating visual styling or describing view structure when useful |
| Background work | `Task`, `Service`, Java executors | Keeping blocking or expensive work off the UI thread |

These APIs fit together: controls and shapes are scene-graph nodes; layout panes are containers that size and position child nodes; events carry user actions; properties and observables expose changes. Use a **control** when it already expresses the interaction, a **layout pane** for ordinary arrangement, and `Canvas` when many simple visuals are better drawn together than represented as individually interactive nodes. `Canvas` trades built-in per-node focus, accessibility, and hit testing for direct drawing control.

Prefer public JavaFX APIs documented for the JavaFX release your app targets. Avoid relying on implementation details of a control's skin or internal scene-graph children; those can change between releases. Also distinguish JavaFX primitives from domain concepts: for example, a `Button` is a UI primitive, while a `Book`, `Task`, or `MindMapNode` belongs to the application's model.

### Application-defined APIs and primitives

Applications can define their own APIs and reusable UI building blocks. A **custom API** is a deliberate contract your application exposes between parts of the code—for example, `board.moveTask(taskId, destination)` or `document.addChapter(chapter)`. A **custom UI primitive** is a reusable visual component, such as a task card or chapter outline, built from JavaFX nodes or, when necessary, a custom control.

| Need | Prefer | Example |
|---|---|---|
| Reuse an interaction or visual arrangement | Compose existing controls in a small view/component class | `TaskCard` composed from `HBox`, `Label`, and `Button` |
| Share a domain operation across screens or tests | A focused model/service method with domain types | `moveTask(TaskId, Column)` |
| A specialized widget with its own interaction, accessibility, and public properties | A custom JavaFX `Control` only when composition is insufficient | A specialized editor or timeline control |
| Draw many simple visual items efficiently | `Canvas` plus explicit model-to-rendering and hit-testing code | A large graph or chart surface |

Keep these contracts small and based on stable concepts. Pass domain values or callbacks into UI components instead of having components reach into unrelated screens or global state. Keep business rules out of custom controls so they can be tested without starting JavaFX. Prefer composing `Button`, `Label`, and layout panes over subclassing `Control` or `Region`; custom controls bring additional responsibilities such as accessibility, keyboard behavior, focus, sizing, and styling. Create one when it solves a real reuse or interaction need—not just to wrap a single JavaFX node.

For example, an application-level API can stay independent of the view (illustrative signature):

```java
boolean moveTask(TaskId id, Column destination);
```

A JavaFX component can then call that operation and render its result. This separation keeps the custom API useful to tests and other UI surfaces, while the component remains a presentation building block.

## The wrong way and the right way to use JavaFX

There is no single architecture that is right for every JavaFX application. The practices below are warning signs and useful defaults—not rigid rules. Choose the simplest design that keeps the UI responsive and the code understandable.

### The wrong way (common pitfalls)

- Put the entire application in one large `Application` subclass or `start()` method, mixing view construction, domain rules, and persistence.
- Use fixed coordinates for ordinary forms and screens, or manually synchronize control values that JavaFX layout and properties can handle.
- Perform file, network, or expensive computation directly in an event handler, blocking the JavaFX Application Thread.
- Treat JavaFX controls as the source of truth for domain data, or let domain rules depend on UI nodes.
- Create bindings, listeners, FXML, or architectural layers everywhere by default, without a concrete need; forgotten listeners and bindings can also retain discarded views.
- Assume JavaFX properties make updates thread-safe, or that JavaFX CSS behaves exactly like browser CSS.

### The right way (practical defaults)

- Keep UI presentation, application actions, and domain rules in clear responsibilities. A small app can still use a single class; split it when doing so improves clarity.
- Use layout panes for responsive composition, CSS for visual styling, and properties/bindings where observable state benefits from them.
- Keep slow work off the JavaFX Application Thread using `Task`, `Service`, or an application-managed executor, and apply UI-observed results on the JavaFX thread.
- Keep domain data independent of controls. Let views forward user intent to focused methods or services, and test domain behavior without launching the UI.
- Manage lifecycle: cancel obsolete work and remove listeners or unbind when views are disposed if they could cause leaks or stale updates.
- Declare JavaFX dependencies and supported versions explicitly, and validate accessibility, keyboard behavior, and error feedback as part of the UI.

For example, avoid doing this in a button handler:

```java
saveButton.setOnAction(event -> {
    // A slow network or disk operation freezes the UI until it returns.
    repository.save(document);
    statusLabel.setText("Saved");
});
```

Instead, run the operation in a background task and update the interface when it completes. For reusable operations, place task creation and error handling in an application service rather than growing the view's event handler:

```java
Task<Void> saveTask = new Task<>() {
    @Override
    protected Void call() throws Exception {
        repository.save(document);
        return null;
    }
};
saveTask.setOnSucceeded(event -> statusLabel.setText("Saved"));
saveTask.setOnFailed(event -> statusLabel.setText("Save failed"));
executor.execute(saveTask);
```

The example assumes `repository`, `document`, `statusLabel`, and an application-owned `executor` are already defined. Production code should also expose actionable error details, manage task cancellation, and shut down the executor with the application.

## Legacy and modern approaches

Here, “legacy” describes common implementation patterns, not a particular Java or JavaFX release. Older code can be perfectly serviceable; the comparison highlights where maintenance becomes difficult as a project grows.

| Concern | Common older pattern | Modern, maintainable alternative |
|---|---|---|
| UI construction | One large `start()` method builds every screen | Small view classes, or FXML for suitable view-heavy screens |
| Responsibilities | UI, business rules, and persistence mixed together | Views delegate to focused application services or a view model |
| UI state | Manually copy values between controls | Observable properties and bindings for state that genuinely needs observation |
| Event handlers | Large handlers perform validation, I/O, and UI updates | Handlers delegate; application logic remains independently testable |
| Layout | Fixed coordinates and sizes | Layout panes that adapt to content and window size |
| Styling | Scattered visual settings in Java | Reusable JavaFX CSS, with Java controlling behavior |
| Background work | Network or file work blocks the UI | `Task`, `Service`, or another managed concurrency approach |
| Errors | Print a stack trace or silently ignore errors | Present useful feedback and log diagnostic details |
| Dependencies | Implicit classpath assumptions | Explicit Maven/Gradle dependencies and, when useful, JPMS modules |
| Testing | Logic can only be exercised through the UI | Unit-test logic separately; add UI tests for important interactions |

A newer API does not automatically improve a design. Bindings can become difficult to follow when overused, and an unnecessary abstraction can make a small screen harder to understand. Prefer clear ownership and direct data flow.

## Counter example

The following examples illustrate two styles. They require the usual JavaFX imports and a JavaFX-enabled project.

### Tightly coupled version

This is concise for a demonstration. The application class owns both the count and its presentation, and manually updates the label after each action.

```java
public class CounterApp extends Application {
    private int count;

    @Override
    public void start(Stage stage) {
        Label value = new Label("0");
        Button increment = new Button("Increment");

        increment.setOnAction(event -> {
            count++;
            value.setText(Integer.toString(count));
        });

        var root = new VBox(10, value, increment);
        root.setAlignment(Pos.CENTER);
        stage.setScene(new Scene(root, 320, 200));
        stage.setTitle("Counter");
        stage.show();
    }
}
```

As more behavior is added—reset, persistence, validation, multiple views—the application class can become responsible for too many things.

### Modern Java + JavaFX version

This version uses `var` for local-variable type inference, a dedicated view-model object for UI state, and a read-only property exposed to the view. The view binds the label to the property, so it does not manually synchronize label text after every change.

```java
import javafx.application.Application;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CounterApp extends Application {
    private final CounterViewModel viewModel = new CounterViewModel();

    @Override
    public void start(Stage stage) {
        var value = new Label();
        value.textProperty().bind(viewModel.countProperty().asString());

        var increment = new Button("Increment");
        increment.setOnAction(event -> viewModel.increment());

        var root = new VBox(12, value, increment);
        root.setAlignment(Pos.CENTER);
        stage.setTitle("Counter");
        stage.setScene(new Scene(root, 320, 200));
        stage.show();
    }

    private static final class CounterViewModel {
        private final ReadOnlyIntegerWrapper count = new ReadOnlyIntegerWrapper(0);

        ReadOnlyIntegerProperty countProperty() {
            return count.getReadOnlyProperty();
        }

        void increment() {
            count.set(count.get() + 1);
        }
    }
}
```

The view model is intentionally small. It could be moved to its own file as the application grows. JavaFX properties are useful for observable presentation state; ordinary Java fields and methods are often simpler for state that does not need to participate in binding.

## Modern Java and JavaFX practices

### Use Java language features where they help

Modern Java offers features such as local-variable type inference (`var`), records, sealed classes and interfaces, switch expressions, and pattern matching. Use them to express intent, not as a checklist. For example, records are a good fit for immutable values crossing application boundaries:

```java
public record Customer(String name, String email) {}
```

A record is not a replacement for a JavaFX observable model when the UI needs to observe individual property changes. Likewise, use a sealed hierarchy when the set of variants is intentionally closed, not simply because the feature is available. Select a project JDK release that supports the syntax you use.

### Prefer layout panes over fixed coordinates

Use `VBox`, `HBox`, `BorderPane`, `GridPane`, `FlowPane`, or `TilePane` to express layout relationships. Fixed coordinates and hard-coded dimensions tend to break when text, fonts, localization, or window dimensions change. Set sensible minimum and preferred sizes where useful, and let the window resize naturally.

### Bind selectively

Bindings are valuable when one observable value should consistently derive from another—for example, disabling a submit button while a form is invalid. For one-off actions, a direct method call can be clearer. Unbind properties when a view is discarded if the binding could otherwise retain objects longer than intended.

### Keep presentation and behavior distinct

Java code should own behavior and state transitions. JavaFX CSS should own visual presentation such as colors, spacing, borders, and typography. Give controls style classes or IDs deliberately; avoid making all layout and styling rules depend on fragile node-tree selectors.

### Choose Java code or FXML intentionally

- **Java-built views** offer compile-time refactoring support and keep small or dynamic views close to their behavior.
- **FXML** can make larger declarative layouts easier to inspect and can help separate layout from controller code.

FXML is not inherently more modern, and it does not replace application architecture. Keep controllers focused; avoid putting persistence and substantial business logic in FXML controllers. When using FXML in a named module, controller packages may need to be opened to `javafx.fxml` for reflection.

A minimal FXML view and controller can look like this (the controller method handles UI intent, not business persistence):

```xml
<!-- src/main/resources/com/example/app/main-view.fxml -->
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.control.Button?>
<?import javafx.scene.control.Label?>
<?import javafx.scene.layout.VBox?>
<VBox xmlns:fx="http://javafx.com/fxml"
      fx:controller="com.example.app.ui.MainController" spacing="12">
    <Label text="Welcome" />
    <Button text="Continue" onAction="#continueAction" />
</VBox>
```

```java
package com.example.app.ui;

import javafx.fxml.FXML;

public class MainController {
    @FXML
    private void continueAction() {
        // Delegate to an application service or view model as needed.
    }
}
```

## Signal-based reactivity in JavaFX

“Signals” usually means observable state values: a component reads a value, and consumers that depend on it are notified when it changes. This style is common in newer UI frameworks. JavaFX does not have a built-in API literally named `Signal`; its long-standing reactive primitives are **properties**, **observables**, **listeners**, and **bindings**. They can express many of the same ideas, but the APIs and lifecycle model are not identical to signal-based frameworks.

| Reactive concept | JavaFX equivalent |
|---|---|
| Writable state signal | `Property<T>` such as `StringProperty` or `BooleanProperty` |
| Read-only state exposed to a view | `ReadOnlyProperty<T>` |
| Derived/computed value | A binding, such as `Bindings.createStringBinding(...)` or a property binding |
| React to a value change | `ChangeListener` or `InvalidationListener` |
| One-way view update | Bind a control property to a model property |
| Two-way form synchronization | Bidirectional binding, used carefully |
| Event stream | JavaFX events, or a stream library such as ReactFX when stream composition is useful |

### Derived state with JavaFX properties

Keep state in one place and derive presentation state instead of manually synchronizing every control. For example, inside a JavaFX view or `start` method, with `javafx.beans.property.SimpleStringProperty` and `javafx.scene.control.Button` imported, a submit button can be disabled while required fields are empty:

```java
var name = new SimpleStringProperty("");
var email = new SimpleStringProperty("");
var submit = new Button("Create account");

submit.disableProperty().bind(
    name.isEmpty().or(email.isEmpty())
);
```

When either property changes, the bound `disable` value updates automatically. For more complex validation, expose a read-only validity property from a view model and bind the view to that. Keep validation rules testable and avoid duplicating them across handlers and bindings.

### Bindings, listeners, and event streams are different tools

- Use a **binding** when a value is derived from other observable values and should stay synchronized.
- Use a **listener** when a change should trigger an effect that is not itself a derived value, such as scheduling a save. Avoid hiding substantial application behavior in listeners.
- Use an **event stream** when events need composition such as filtering, combining, debouncing, or transformation. A library such as ReactFX can help with this style, but it is an additional dependency and is not required for ordinary JavaFX applications.
- Use a direct method call for a simple user action. Not every interaction needs a reactive abstraction.

### Reactive state and architecture

A view model can expose read-only JavaFX properties and explicit action methods. The view observes state and forwards user intent; it should not become the owner of domain rules. Prefer one-way binding from view-model state into controls. Bidirectional binding is convenient for simple forms, but can obscure validation, conversion, and ownership when several layers share writable state.

Do not confuse JavaFX property binding with automatic thread safety. Properties and scene-graph changes generally belong on the JavaFX Application Thread. Background results should be handed back to that thread before updating UI-observed state. Remove listeners and unbind when a view is disposed if they may retain it or cause updates after navigation.

If a project wants a signal API specifically, evaluate a JavaFX-compatible library or framework against its needs: JavaFX version support, maintenance, threading rules, debugging, disposal/lifecycle behavior, and interoperability with standard controls. Avoid layering a second reactive system on top of JavaFX properties without a clear benefit.

A property-backed form view model can keep validation state observable while exposing mutation through methods:

```java
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public final class RegistrationViewModel {
    private final StringProperty name = new SimpleStringProperty("");
    private final StringProperty email = new SimpleStringProperty("");
    private final ReadOnlyBooleanWrapper valid = new ReadOnlyBooleanWrapper();

    public RegistrationViewModel() {
        BooleanBinding isValid = name.isEmpty().not().and(email.isEmpty().not());
        valid.bind(isValid);
    }

    public StringProperty nameProperty() { return name; }
    public StringProperty emailProperty() { return email; }
    public ReadOnlyBooleanProperty validProperty() { return valid.getReadOnlyProperty(); }
}
```

For real validation, replace the non-empty check with domain-appropriate rules and expose error messages as observable state. Note that a simple string property accessor is writable; expose read-only wrappers when the view should not own the source of truth.

## Organizing a desktop application

A growing application can separate these responsibilities:

- **View:** JavaFX nodes, layout, accessibility labels, and presentation wiring.
- **View model or presenter:** observable screen state and user-action methods.
- **Application service:** coordinates a user-facing operation or use case.
- **Domain model:** core rules and concepts, ideally independent of JavaFX.
- **Repository / adapter:** persistence, network APIs, or other external systems.
- **CSS and resources:** stylesheets, icons, images, and localized text.

One possible package layout is:

```text
src/main/java/com/example/app/
  App.java
  ui/
    MainView.java
    MainViewModel.java
  application/
    LoadItems.java
  domain/
    Item.java
  infrastructure/
    FileItemRepository.java
src/main/resources/com/example/app/
  styles/app.css
  views/main-view.fxml
  i18n/messages.properties
```

This is an example, not a mandatory architecture. Introduce layers when they clarify responsibilities, enable testing, or make changes safer. Avoid a class for every trivial operation.

### Modeling a connected, hierarchical domain

A mind map is more complex than a flat list: nodes have identity, parent/child relationships, editable content, and layout state. Keep these concepts in a domain model rather than making JavaFX `Node` instances the data source. Stable IDs are safer than list indexes because nodes can be reordered or deleted. For a strict tree, each non-root node has one parent; a general graph needs explicit edges and cycle rules instead.

The following is a modeling sketch, not a complete compilable implementation (imports, constructors, and mutation methods are intentionally omitted):

```java
public record MindMapId(UUID value) {}
public record MindNodeId(UUID value) {}
public record Point(double x, double y) {}
public record MindNodeData(MindNodeId id, String text, Point position) {}

public final class MindMap {
    private final MindMapId id;
    private final Map<MindNodeId, MindNodeData> nodes;
    private final Map<MindNodeId, MindNodeId> parentByChild;

    // Constructor and mutation methods should defensively copy collections
    // and enforce invariants (unique IDs, valid parent references, one root).
}
```

This sketch separates persisted/domain data from JavaFX controls. A fuller model should define operations such as `addChild`, `moveSubtree`, `rename`, and `removeSubtree`, and validate invariants at those boundaries. Decide whether layout coordinates are persisted user-authored state or derived state. If multiple parents, cross-links, or references are allowed, represent edges explicitly and define how cycles are prevented or handled.

For large models, avoid exposing mutable collections. Return immutable snapshots and use commands or domain methods for changes. Keep JavaFX properties in a view model when UI observation is needed; do not make domain entities depend on the JavaFX toolkit unless that coupling is an intentional trade-off.

### Modeling choices for different domains

Choose the model shape from the domain's rules and operations, not from the control used to display it:

| Model shape | Suitable when | Typical representation | Watch out for |
|---|---|---|---|
| Flat collection | Items are independent | `List<Item>` or `Map<Id, Item>` | Avoid relying on list position as identity |
| Tree | Each child has at most one parent; no cycles | Nodes plus `parentId`, or parent-owned children | Moving/removing a branch must preserve parent and root invariants |
| Directed acyclic graph (DAG) | Nodes may be shared by multiple parents, but cycles are invalid | Nodes plus directed edges | Deleting a node and deleting an edge have different semantics |
| General graph | Arbitrary links or cycles are meaningful | Node table plus edge table | Traversal must account for cycles; define edge direction and multiplicity |
| Relational/normalized | Data has reusable entities, constraints, and queries | Entities/tables connected by IDs | Keep persistence schema concerns out of UI controls |
| Document/value object | Data is mostly owned as one aggregate and saved together | Immutable records containing nested values | Copy/update semantics and document versioning matter |
| Event/command model | History, undo/redo, audit, or collaboration is central | Commands/events applied to state | More complexity; event evolution and replay need design |

For a mind map, choose a strict tree if every idea belongs to exactly one branch. If cross-links are first-class, keep tree containment separate from references: a containment edge answers “who owns this child?” while a reference edge answers “what else is related?” That distinction makes delete, move, serialization, and display rules much clearer.

A normalized snapshot can represent either relationship explicitly:

```java
record NodeId(UUID value) {}
record MapNode(NodeId id, String text, double x, double y) {}
record Containment(NodeId parentId, NodeId childId) {}
record Reference(NodeId fromId, NodeId toId, String label) {}
record MindMapSnapshot(
        UUID mapId,
        int schemaVersion,
        List<MapNode> nodes,
        List<Containment> containment,
        List<Reference> references) {}
```

The snapshot is a transfer/persistence shape, not necessarily the live domain API. On load, validate unique IDs, references to existing nodes, exactly one root if required, no containment cycles, and any limits on cross-links. Keep file schema versioning separate from the Java class version so stored maps can evolve safely.

Other useful modeling distinctions:

- **Entity vs. value:** entities have stable identity (`NodeId`); values such as color, point, or font can be compared by their contents.
- **Domain model vs. DTO:** domain objects enforce rules; DTOs/snapshots move data across persistence or API boundaries.
- **Domain model vs. view model:** the view model may contain selected node, validation messages, and JavaFX properties—state that is not part of the saved map.
- **Containment vs. ordering:** parent-child membership does not always imply display order. If order matters, store an explicit position/index or sequence key and define how it changes on insert/move.
- **Persisted vs. derived state:** node text and user-arranged coordinates are usually persisted; selection, hover, and temporary drag offsets usually are not. Automatic layout coordinates may be derived and recomputed.

## Layout strategies for different desktop apps

There is no single best layout for every desktop application. Choose containers according to the relationships between content, and combine them to form the overall window. JavaFX layout panes calculate child positions and sizes; avoid treating a window as a fixed canvas unless the content genuinely needs precise positioning.

| Application style | Useful JavaFX layout strategy | Why it fits |
|---|---|---|
| Data-entry form or settings screen | `GridPane` for label/control rows, often inside a `ScrollPane` | Aligns fields into columns and accommodates longer forms |
| Tool or dashboard | `BorderPane` as the window shell; `HBox`, `VBox`, or `TilePane` for regions | Gives clear top/side/center areas while allowing each region to use its own layout |
| Document editor or IDE | `BorderPane` with `SplitPane`, `TabPane`, and `ToolBar` | Supports resizable work areas, side panels, and multiple documents |
| File browser or master-detail app | `SplitPane` with `TreeView` or list on one side and detail content on the other | Lets users control the balance between navigation and content |
| Gallery, catalog, or card collection | `FlowPane` or `TilePane`, often in a `ScrollPane` | Places items in a wrapping or regular grid as available space changes |
| Table-centric business app | `BorderPane` or `VBox` around `TableView`, with filters and actions in toolbars | Gives the table the expandable central area and keeps controls discoverable |
| Wizard or onboarding flow | A screen-sized `BorderPane` or `VBox`, with content in the center and navigation actions at the bottom | Keeps step content distinct from consistent Back/Next/Cancel actions |
| Media or drawing canvas | `StackPane` or a custom `Pane` for layered or coordinate-based content | Supports overlays or domain-specific positioning when ordinary flow layout is not appropriate |

These are starting points, not prescriptions. A single application may combine several strategies: a `BorderPane` for the main window, a `SplitPane` in its center, and a `GridPane` inside a settings tab.

### Nested layout composition

Complex desktop screens should be built as a hierarchy of regions, with each container responsible for one local layout problem. Think from the outside in: window shell, major work areas, then controls within each area. Avoid one giant pane that knows every control, and avoid nested containers that contribute no meaningful sizing or alignment behavior.

For a mind-map editor, a useful composition could be:

```text
BorderPane (application window)
├── top: VBox
│   ├── MenuBar
│   └── ToolBar
├── center: SplitPane
│   ├── left: BorderPane (outline/navigation)
│   │   ├── top: search field
│   │   └── center: TreeView<MindNodeId>
│   └── center: BorderPane (editor)
│       ├── center: ScrollPane / transformed map surface
│       └── bottom: status and zoom controls
└── bottom: status bar
```

The tree/outline and canvas are two views of the same model, not separate copies of the map data. Selection should synchronize through a selected node ID in the view model. A `SplitPane` lets the user resize navigation versus canvas; each side can independently use its own nested panes.

```java
var outline = new TreeView<MindNodeId>();
var mapSurface = new Pane();
var mapScroll = new ScrollPane(mapSurface);
mapScroll.setPannable(true);

var editor = new BorderPane(mapScroll);
editor.setBottom(new HBox(8, new Label("Zoom"), zoomSlider));

var split = new SplitPane(new BorderPane(outline), editor);
split.setDividerPositions(0.24);
var window = new BorderPane();
window.setTop(new VBox(menuBar, toolBar));
window.setCenter(split);
window.setBottom(statusBar);
```

This snippet is a structural sketch: `TreeView` needs a populated tree model and the map surface needs its own layout/zoom policy. Keep nested panes responsible for sizing and alignment, not business rules. For deeply nested UIs, extract named view classes (`MapEditorView`, `OutlineView`, `InspectorView`) so ownership and layout remain understandable.

### Nested layouts are not domain hierarchies

A UI can be nested without the data being a tree, and a tree-shaped domain does not require one UI container per model node. Do not construct a nested `VBox` for every mind-map node just to mirror parent/child relationships: a large map is better rendered on a dedicated surface with explicit coordinates or a layout algorithm. Use `TreeView` for an outline; use a canvas/custom pane or graph visualization for a spatial map. These are different projections of the same domain data.

## Graph and canvas layout exploration

Once an app displays connected nodes on a canvas, ordinary layout panes no longer solve the whole problem. They can compose the editor chrome, but a graph-layout strategy must decide where the graph's nodes and edges belong. Keep the **model**, **layout algorithm**, and **renderer** separate: the model defines relationships, the algorithm calculates positions, and the renderer turns positions and edges into JavaFX visuals.

### Choose a graph layout by task

| Strategy | Good fit | Trade-offs |
|---|---|---|
| User-arranged / manual | Mind maps, whiteboards, diagrams where spatial meaning is user-authored | Preserves user intent; needs drag, pan, zoom, and overlap handling |
| Layered/tree | Organization charts, dependency trees, workflows with direction | Predictable levels; wide/deep trees can consume substantial space |
| Radial | Compact hierarchies or focus-centered exploration | Uses space efficiently around a center; labels and uneven subtrees can collide |
| Force-directed | Exploratory networks with many cross-links | Reveals clusters; may move on each run and can be expensive or visually unstable |
| Grid / swimlane | Workflows with categories, stages, or ownership lanes | Strong alignment and comparison; requires meaningful categories and lane rules |
| Timeline / sequence | Events ordered by time or process steps | Makes temporal order clear; is unsuitable when arbitrary links dominate |

A mind map often benefits from a **hybrid**: an automatic tree layout creates a readable initial arrangement, then users can move nodes manually. Record whether positions are manually pinned. When rerunning layout, preserve pinned positions and clearly communicate if unpinned nodes move.

### Separate world coordinates from screen coordinates

Store or calculate node positions in a graph's **world coordinate** space. Apply viewport pan and zoom only when rendering. This avoids rewriting every node's model position when the user zooms, and it makes save/load and fit-to-content behavior easier to define. Keep selection, drag preview, and viewport state separate from persistent node data unless the product explicitly saves them.

For a tree layout, a common simple algorithm assigns horizontal position by depth and vertical position by leaf order; each parent is centered over its children. The algorithm should return positions rather than directly mutating JavaFX controls:

```java
Map<NodeId, Point> layoutTree(MindMapSnapshot map, double levelGap, double siblingGap) {
    // 1. Visit children before parents; assign each leaf the next free y slot.
    // 2. Assign each parent the average y of its children.
    // 3. Set x = depth * levelGap for every node.
    // 4. Return an immutable NodeId -> Point map for the renderer.
}
```

This pseudocode intentionally leaves out details such as variable node dimensions, multiple roots, collapsed branches, and edge routing. A production layout should account for actual node bounds and labels rather than treating all nodes as identical points.

### Make the canvas usable at scale

- Put the graph surface inside a viewport with pan and zoom; keep toolbars and inspectors outside the transformed graph so they remain a stable size.
- Provide fit-to-content, reset zoom, and center-on-selection actions.
- Anchor connectors at node boundaries, route edges to reduce crossings, and draw edges behind nodes.
- Keep hit targets and text readable at useful zoom levels; consider hiding secondary detail when zoomed far out.
- For large maps, avoid one heavyweight JavaFX control per visual primitive if profiling shows scene-graph overhead. A `Canvas` can render many simple edges/nodes efficiently, but requires custom hit testing, focus, accessibility, and redraw logic. A scene graph is easier when nodes need independent interaction.
- Consider virtualization or culling: do not create/render off-screen details unnecessarily for very large graphs.

## Geospatial and map-based JavaFX applications

JavaFX can host map-oriented desktop interfaces, but it does not provide a full geographic information system (GIS) or a built-in slippy map control. Choose an integration strategy based on whether the app needs interactive online maps, offline maps, GIS analysis, or a small custom visualization.

### Integration approaches

| Approach | Suitable for | Trade-offs |
|---|---|---|
| JavaFX `Canvas` or custom `Pane` | Focused map visualization, custom overlays, small datasets | Full control; projection, tile loading, rendering, hit testing, and accessibility are your responsibility |
| `WebView` with a JavaScript mapping library | Rich interactive web maps and mature map controls | Web stack and Java/JS boundary; network, content security, and runtime compatibility need care |
| GIS library plus JavaFX renderer | Desktop GIS workflows, data conversion, spatial queries, and analysis | GIS libraries handle data/operations, but are not automatically JavaFX UI controls; integration and dependency size matter |
| Static image or tile viewer | Read-only maps, offline plans, simple local datasets | Simpler and predictable; limited interaction and data exploration |

A common architecture keeps geographic data and operations in Java services, then presents results in a JavaFX view. Libraries such as GeoTools provide Java geospatial data and processing capabilities; they are not a JavaFX map widget. A web mapping library can be embedded in JavaFX `WebView`, but that makes the map surface a web application hosted inside the desktop app. Check current library/platform support, licenses, and version compatibility before selecting dependencies.

### `WebView` integration sketch

A local HTML page can host a JavaScript map library, while JavaFX controls surround the `WebView`. This approach requires the JavaFX Web module (`javafx-web` dependency and `requires javafx.web;` in a named module), in addition to controls. Load trusted, bundled content when possible; online basemaps and scripts may require network access, attribution, service terms, and an API key.

```java
var mapView = new WebView();
var engine = mapView.getEngine();
engine.load(getClass().getResource("/map/index.html").toExternalForm());

var root = new BorderPane(mapView);
root.setTop(new ToolBar(new Button("Zoom in"), new Button("Locate")));
```

JavaScript interaction should be established only after the page has loaded. Validate and encode data crossing the Java/JavaScript boundary. Do not expose unrestricted Java objects to untrusted web content, and do not assume the WebView engine has the same capabilities as a current standalone browser. Test the required mapping library against the WebView bundled with the chosen JavaFX release.

### Geographic concepts the UI must respect

- **Coordinate reference systems (CRS):** Know whether coordinates are longitude/latitude or projected map coordinates. Do not treat degrees as screen pixels.
- **Projection:** A projection transforms geographic coordinates into a 2D plane; it introduces distortion. Select one appropriate for the region and task.
- **Extent and scale:** Fit-to-region, zoom limits, and scale bars should use map coordinates and viewport dimensions consistently.
- **Tiles and attribution:** Tile services have usage policies, caching rules, attribution requirements, and sometimes authentication. Do not assume public tile endpoints are free for unrestricted production use.
- **Geometries and boundaries:** Handle points, lines, polygons, holes, invalid geometries, and coordinates crossing the antimeridian where relevant.
- **Coordinate precision:** Preserve source precision in the model; simplify geometry only for display at a particular zoom level.
- **Offline use:** Plan for local data, tile caching/licensing, and graceful behavior when network services are unavailable.

Keep map data in geographic/domain coordinates; transform to screen coordinates at the rendering boundary. On pan or zoom, update the viewport transform rather than rewriting persisted source coordinates. Keep selection and feature identity stable across redraws by using IDs, not pixel positions.

A deliberately limited example maps longitude/latitude into a fixed regional viewport. It demonstrates the transform boundary only; it is not a general projection and does not handle wrapping, clipping, or geodesic distance:

```java
record GeoPoint(double longitude, double latitude) {}

Point2D toScreen(GeoPoint point, Bounds extent, double width, double height) {
    double x = (point.longitude() - extent.getMinX()) / extent.getWidth() * width;
    double y = (extent.getMaxY() - point.latitude()) / extent.getHeight() * height;
    return new Point2D(x, y); // invert latitude for screen coordinates (Y grows downward)
}

void drawPoint(GraphicsContext graphics, GeoPoint point, Bounds extent,
               double width, double height) {
    Point2D screen = toScreen(point, extent, width, height);
    graphics.fillOval(screen.getX() - 4, screen.getY() - 4, 8, 8);
}
```

In real applications, use a CRS-aware projection library for transformations and spatial calculations. This basic extent mapping is suitable only for a small illustration where the coordinate assumptions are explicit.

### A practical first map experiment

Start with a small local dataset of points or paths. Render a background and points on a `Canvas`, add pan/zoom, and let the user select a feature. Then compare that implementation with a `WebView` map using the same domain objects. Measure startup, rendering, interaction latency, offline behavior, and implementation complexity. This comparison makes the trade-offs concrete without committing the whole app to one renderer.

## Understand the main layout panes

- **`BorderPane`** divides a window into top, bottom, left, right, and center regions. The center receives remaining space, making it a useful application shell. It is not a general-purpose grid; use another pane inside a region when that region needs more structure.
- **`VBox` and `HBox`** arrange children vertically or horizontally. They are good for toolbars, action rows, and simple forms. Use spacing, padding, alignment, and growth priorities deliberately rather than inserting empty spacer nodes everywhere.
- **`GridPane`** lays out controls in rows and columns. It works well for forms, but labels and fields should be given sensible sizing and column growth rules so the field column—not the labels—takes extra width.
- **`StackPane`** layers nodes and can center or overlay content. It suits loading indicators and overlays; it is not a substitute for a complete responsive layout.
- **`FlowPane` and `TilePane`** wrap or tile children, useful for variable collections of controls or cards. For large collections, consider a virtualized control instead of creating every item as a node.
- **`SplitPane`** provides user-adjustable dividers between content areas. Choose sensible initial divider positions and minimum sizes so a pane cannot be collapsed into unusability.
- **`ScrollPane`** makes content scrollable; it does not by itself make content responsive. Set fit-to-width or fit-to-height behavior when appropriate, and avoid nesting scrollable containers without a clear reason.
- **`Pane` and custom layout** allow precise positioning. Use them for diagrams, maps, canvases, and other coordinate-based interfaces—not ordinary forms, which should adapt to content and window size.

### Example: compose layouts instead of positioning every control

This shell combines a top toolbar, a left navigation area, and expandable central content. Each region can be replaced with a more specialized view as the application evolves.

```java
var toolbar = new ToolBar(new Button("New"), new Button("Open"));
var navigation = new ListView<String>();
navigation.getItems().addAll("Overview", "Projects", "Settings");
var content = new StackPane(new Label("Select a section"));

var split = new SplitPane(navigation, content);
split.setDividerPositions(0.25);

var root = new BorderPane();
root.setTop(toolbar);
root.setCenter(split);
```

For a form, a `GridPane` can keep labels aligned while allowing the input column to grow:

```java
var form = new GridPane();
form.setHgap(10);
form.setVgap(12);
form.setPadding(new Insets(16));

var nameField = new TextField();
var emailField = new TextField();
form.addRow(0, new Label("Name"), nameField);
form.addRow(1, new Label("Email"), emailField);
GridPane.setHgrow(nameField, Priority.ALWAYS);
GridPane.setHgrow(emailField, Priority.ALWAYS);
```

The enclosing pane must also have room to grow for those column constraints to take effect. For a lengthy form, place the form in a `ScrollPane` and ensure it can fit the viewport width rather than forcing horizontal scrolling unnecessarily.

### Make layouts resilient

- Start with relationships—“toolbar above content,” “label beside field”—rather than pixel coordinates.
- Let the primary content region grow. Use `Priority.ALWAYS`, `VBox.setVgrow`, `HBox.setHgrow`, or `GridPane` constraints only where extra space belongs.
- Use min/pref/max sizes with care. A fixed preferred size may be a useful starting point, but fixed width and height on every child prevent natural resizing.
- Test narrow, wide, and short windows. Decide what should shrink, scroll, wrap, or disappear when space is constrained.
- For dense applications, use menus, toolbars, tabs, or collapsible side panels to manage complexity instead of compressing every action into one row.
- Use virtualized controls such as `ListView`, `TableView`, and `TreeView` for large data sets; avoid building thousands of ordinary nodes in a `VBox`.
- Keep spacing and alignment consistent, preferably through shared CSS classes and a small set of design values.

Absolute positioning is appropriate when position is part of the content's meaning—for example, nodes on a diagram or objects in a map. In those cases, model coordinates and resizing behavior explicitly, often with a custom `Pane`. It is usually a poor choice for general application screens because text length, font scaling, localization, and window resizing invalidate hard-coded coordinates.

## Navigation and window management

Desktop apps use different navigation patterns. A focused utility may use one window and dialogs; a document-centric tool may use multiple windows or tabs; a workflow app may keep one primary stage and swap its central view. Choose deliberately and keep navigation state predictable.

- Keep a stable application shell (menus, toolbar, status area) while changing the central view when that suits the app.
- Use `TabPane` for a small set of parallel workspaces, not as a substitute for a clear information hierarchy.
- Use `Dialog` or `Alert` for short decisions and confirmations; avoid stacking modal dialogs or using them for routine navigation.
- Define ownership and close behavior for secondary `Stage`s. Decide what happens to unsaved work before a window closes.
- Preserve useful state such as selection or scroll position when users navigate back.
- Keep keyboard shortcuts discoverable and avoid conflicts with standard platform shortcuts.

Avoid creating a new stage for every screen without a clear user need. Multiple windows suit documents, inspectors, or detached tools, but introduce focus, ownership, and cleanup concerns.

A simple single-window navigation shell can replace the center view while preserving the stage and surrounding application chrome:

```java
var shell = new BorderPane();
var home = new Button("Home");
var settings = new Button("Settings");
var navigation = new HBox(8, home, settings);
shell.setTop(navigation);
shell.setCenter(new HomeView());

home.setOnAction(event -> shell.setCenter(new HomeView()));
settings.setOnAction(event -> shell.setCenter(new SettingsView()));
```

For a real app, avoid constructing a new view on every click if that loses expensive or user-entered state. A navigation service or view factory can manage view creation and state restoration.

## Data, persistence, and validation

Keep data access out of controls and event handlers. Let a view model or application service coordinate user actions, and put persistence behind an interface when that improves testing or allows storage to change. A small app does not need a repository abstraction for every file operation; add boundaries when they clarify behavior.

Validate input in the UI for prompt feedback, and enforce essential rules again in the application/domain layer. UI validation alone does not guarantee imported or stored data is valid. Avoid silently discarding input, and make save status and failures visible. For persistence, consider cancellation, atomic writes, schema changes, and recovery from partial failures as appropriate. Never perform slow persistence synchronously in an event handler.

Keep the boundary small and injectable so application logic can be tested with an in-memory implementation:

```java
public interface NoteRepository {
    List<Note> findAll() throws IOException;
    void save(Note note) throws IOException;
}

public record Note(UUID id, String text) {}

public final class CreateNote {
    private final NoteRepository repository;

    public CreateNote(NoteRepository repository) {
        this.repository = repository;
    }

    public Note create(String text) throws IOException {
        var cleaned = text.strip();
        if (cleaned.isEmpty()) throw new IllegalArgumentException("Note cannot be empty");
        var note = new Note(UUID.randomUUID(), cleaned);
        repository.save(note);
        return note;
    }
}
```

Imports are omitted here for readability. The UI should call this use case asynchronously when repository operations may take noticeable time.

## Errors and logging

Show concise, actionable messages to users; record technical context for developers. Do not expose stack traces, secrets, or raw internal exception details in dialogs. Include enough context in logs to diagnose failures while avoiding sensitive data. Use a consistent logging approach rather than scattered `System.out.println` calls.

Handle expected failures near the operation that can explain or recover from them. Offer retry, cancel, or fallback choices when appropriate. Avoid catch-all handlers that swallow errors and leave the UI appearing successful.

For example, present a safe message while logging the exception for diagnosis:

```java
try {
    createNote.create(editor.getText());
} catch (IllegalArgumentException ex) {
    statusLabel.setText(ex.getMessage()); // expected validation feedback
} catch (IOException ex) {
    logger.log(Level.SEVERE, "Could not save note", ex);
    new Alert(Alert.AlertType.ERROR,
            "The note could not be saved. Check the folder and try again.").show();
}
```

This synchronous snippet illustrates error handling only. If saving can block, run it in a background task and deliver the outcome to the UI thread.

## Theming and visual design

JavaFX CSS is not browser CSS: supported properties and selectors differ. Organize stylesheets, use semantic style classes, and verify styles against the JavaFX version in use. Define shared spacing, colors, and typography consistently; avoid brittle selectors that depend on skin internals.

If supporting light and dark themes, make switching explicit, check contrast and focus indicators, and test dialogs and controls—not just the main screen. Consider platform conventions while maintaining a consistent product identity. Use appropriately scaled icons and accessible text for icon-only controls. Verify appearance on each supported OS and display scale.

Attach stylesheets to the scene and switch between complete stylesheets rather than scattering color mutations throughout event handlers:

```java
var lightTheme = getClass().getResource("/styles/light.css").toExternalForm();
var darkTheme = getClass().getResource("/styles/dark.css").toExternalForm();
var scene = new Scene(root, 900, 600);
scene.getStylesheets().setAll(lightTheme);

themeChoice.setOnAction(event -> {
    var selected = themeChoice.getValue();
    scene.getStylesheets().setAll("Dark".equals(selected) ? darkTheme : lightTheme);
});
```

```css
/* light.css */
.root { -fx-font-size: 14px; -fx-base: #f4f4f4; }
.primary-action { -fx-font-weight: bold; }
```

## UI design and accessibility

A desktop interface should work for more than the developer's machine and input device:

- Use layout panes and test at different window sizes and display scaling settings.
- Ensure controls can be reached and operated with a keyboard; provide sensible focus order and shortcuts where appropriate.
- Give controls meaningful accessible text, especially for icon-only buttons and custom controls.
- Do not communicate state using color alone. Include text, icons, or another distinguishable cue.
- Use clear labels, validation feedback, and confirmation for destructive actions.
- Support localization with resource bundles rather than embedding user-facing text throughout code. Allow for translated text to be longer. For example:

```java
var messages = ResourceBundle.getBundle("com.example.app.i18n.messages", userLocale);
var title = new Label(messages.getString("window.title"));
```

```properties
# messages.properties
window.title=Project Overview
```
- Use consistent spacing and typography, and check contrast in the chosen theme.

Set accessible text for controls whose meaning is not conveyed by visible text, and provide a tooltip as an additional—not sole—source of help:

```java
var refresh = new Button();
refresh.setGraphic(new ImageView(refreshIcon));
refresh.setAccessibleText("Refresh results");
refresh.setTooltip(new Tooltip("Refresh results"));
```

## Concurrency and application lifecycle

JavaFX event handlers and scene-graph updates run on the JavaFX Application Thread. Blocking that thread freezes input and painting. Move slow file, database, network, and CPU-heavy work to a background executor; return results to the UI thread safely. JavaFX `Task` and `Service` provide lifecycle and observable state support for common background operations.

Handle completion, cancellation, and failure explicitly. Show a useful message to the user and log technical details for diagnosis. Avoid creating unmanaged threads for every action, and avoid updating scene-graph nodes directly from a background thread.

Also consider lifecycle behavior: release resources when windows close, cancel work that is no longer needed, and avoid retaining references to discarded views through listeners or bindings. Use JavaFX animation and timers with care, and stop them when their owning screen is no longer active.

A `Task` moves blocking work off the UI thread; its event handlers are delivered on the JavaFX Application Thread. Use an application-owned executor and shut it down when the application exits:

```java
private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

private void loadItems() {
    var task = new Task<List<Item>>() {
        @Override
        protected List<Item> call() throws Exception {
            return repository.loadItems(); // background thread
        }
    };

    task.setOnSucceeded(event -> items.setAll(task.getValue()));
    task.setOnFailed(event -> showLoadError(task.getException()));
    ioExecutor.execute(task);
}

@Override
public void stop() {
    ioExecutor.shutdownNow();
}
```

Import `java.util.concurrent.ExecutorService` and `Executors`. In a long-lived app, also expose cancellation, prevent stale results from overwriting newer requests, and avoid shutting down a shared executor while another window still needs it.

## Performance

Most JavaFX controls and layouts need no special optimization. Measure representative workloads first. Common issues include creating huge numbers of scene-graph nodes, doing expensive work during layout or event handling, repeatedly rebuilding entire views, and loading full-resolution images where thumbnails suffice.

Use virtualized controls (`ListView`, `TableView`, `TreeView`) for large collections. Keep expensive work off the JavaFX Application Thread, and avoid excessive listeners or bindings that make dependencies difficult to track. For custom drawing, `Canvas` can suit many graphical objects when individual scene-graph nodes are unnecessary; it trades built-in node behavior for explicit drawing and hit-testing.

Measure startup time, memory, and responsiveness on realistic data and hardware. Avoid caching, pooling, or custom layout code without evidence that it solves a measured problem.

## Project setup, testing, and distribution

### Build and modules

Use Maven or Gradle to declare the JDK target, JavaFX modules, and any third-party libraries. JavaFX is not bundled with current JDK releases. The exact dependency configuration depends on the JavaFX version, build tool, operating system, and whether the project is modular.

A modular application commonly requires `javafx.controls`, and `javafx.fxml` when loading FXML. The application module should declare what it uses and exports or opens only the packages that need to be accessible. Follow the official OpenJFX setup guidance for the project's chosen versions and target platforms. A minimal module descriptor might be:

```java
module com.example.app {
    requires javafx.controls;
    requires javafx.fxml;

    exports com.example.app;
    opens com.example.app.ui to javafx.fxml;
}
```

The build tool must still provide the matching JavaFX modules and platform-specific artifacts; a module descriptor alone does not configure the runtime.

### Testing

- Unit-test domain rules and application services without launching JavaFX.
- Test view-model behavior, validation, and state transitions independently where practical.
- Add UI-level tests for key workflows, keyboard interaction, and regressions.
- Keep tests deterministic; isolate filesystem, network, and time-dependent behavior behind replaceable collaborators.

Not every project needs a large UI automation suite. Start with the behavior most likely to break or most important to users. Business logic can be unit-tested without starting the JavaFX toolkit:

```java
@Test
void createRejectsBlankNotes() {
    var repository = new InMemoryNoteRepository();
    var createNote = new CreateNote(repository);

    assertThrows(IllegalArgumentException.class, () -> createNote.create("  "));
    assertTrue(repository.findAll().isEmpty());
}
```

A UI test should focus on a user workflow and use a JavaFX-aware test setup; do not assume ordinary unit-test threads can safely construct or manipulate scene-graph nodes.

### Packaging and updates

Running an application from an IDE is not the same as distributing it. Decide which operating systems and CPU architectures are supported, how users install and launch the app, and how the Java runtime and JavaFX libraries are supplied. Options include a runtime image (often built with `jlink`/`jpackage`) or a platform-specific installer. Native packages generally need to be built and tested for their target OS; signing, notarization, and installer requirements vary by platform.

Plan application updates and security maintenance, including refreshing bundled runtimes and dependencies. Test clean installation, launch, upgrade, and uninstall on each supported platform—not just IDE execution. Consult current OpenJFX and JDK packaging documentation because requirements change across releases.

## Further experiments

These experiments extend the mind-map and JavaFX examples. Each can be implemented behind a small interface and compared using the same sample data and user tasks:

1. **Compare graph layouts:** Implement tree/layered and radial placement for one mind map; evaluate overlap, readability, stability, and how well manually pinned nodes are preserved. Add force-directed layout only if cross-links make it useful.
2. **Benchmark rendering:** Render the same graph as independent JavaFX nodes and as `Canvas` drawing. Compare frame time, memory, hit testing, keyboard access, and accessibility as node counts grow.
3. **Add versioned persistence:** Save a snapshot with a schema version, load it, and test older versions, duplicate IDs, missing parents, and cycles. Keep migrations separate from UI code.
4. **Compare undo/redo strategies:** Prototype command history versus periodic immutable snapshots for adding, moving, renaming, and deleting a subtree. Compare memory cost and correctness.
5. **Extend the model:** Begin with a strict tree, then add reference edges. Decide whether deleting a node removes its references, what moving a subtree means, and how cycles are prevented.
6. **Explore complex interactions:** Combine a spatial canvas with an outline or inspector; synchronize selection by stable ID and test keyboard navigation, focus, zoom/pan, and resize behavior.
7. **Try geospatial rendering:** Plot a local GeoJSON dataset in a JavaFX `Canvas`, then host a web mapping library in `WebView`. Compare projections, interaction, offline support, and dependency/runtime costs.

For meaningful comparisons, keep the data and user task constant, record the chosen Java/JavaFX/library versions, and write down both qualitative observations and measurable results. Avoid treating a single benchmark or layout screenshot as a universal answer.

## Refactoring checklist

When comparing or modernizing an implementation, ask:

1. Is the UI responsive during file, network, or expensive compute work?
2. Can business rules be tested without constructing a window?
3. Is each view's state owned and updated in one clear place?
4. Do bindings simplify synchronization, or obscure the data flow?
5. Does the layout adapt to resizing, scaling, and longer translated text?
6. Can users navigate the interface with a keyboard and understand errors?
7. Are dependencies, Java version, and JavaFX version explicit and reproducible?
8. Are resources, listeners, and background tasks cleaned up appropriately?
9. Is the new structure solving a real maintenance problem, or just adding layers?

## Examples

Runnable examples live under [`examples/`](examples/): a [JavaFX mind-map editor](examples/mindmap/README.md), a [book-drafting app](examples/book-drafter/README.md) with Markdown import/export, and a [drag-and-drop Kanban board](examples/dnd-kanban-board/README.md). Each example documents its requirements and run instructions.

## Repository status and comparison workflow

The root README documents comparison principles and illustrative snippets. The mind-map project is a runnable modern-style example, but this repository does not yet contain a paired legacy implementation of that same feature. Do not treat the root README snippets as a complete buildable application.

For each feature comparison, document:

- The user-visible behavior and any shared requirements.
- How to build and run each version, including the required JDK and JavaFX versions.
- What changed in layout, state management, navigation, styling, concurrency, and testing.
- Trade-offs and any behavior that intentionally differs.

## What this repository compares

The repository is intended to present the same desktop GUI feature in two implementations:

1. **Old implementation:** a straightforward or legacy-style version, with its limitations and trade-offs documented.
2. **New implementation:** a modern Java and JavaFX version, with clearer responsibilities and appropriate use of JavaFX capabilities.

Compare behavior, readability, testability, accessibility, responsiveness, and ease of change—not just line count or API age. The best implementation is the one that meets the application's needs while remaining understandable to the next person who has to maintain it.
