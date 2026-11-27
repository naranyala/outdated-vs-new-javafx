# JavaFX Desktop Development: Legacy vs. Modern Java

This repository explores how the same desktop GUI can be implemented in an older, tightly coupled style and a modern, maintainable style using Java and JavaFX. It is intended as a practical comparison: understand the trade-offs, then choose the simplest approach that fits the application.

> **Modern does not mean complicated.** A small utility may be best as one Java class. FXML, dependency injection, a view-model layer, and modules are tools—not goals in themselves.

## Contents

- [JavaFX basics](#javafx-basics)
- [Legacy and modern approaches](#legacy-and-modern-approaches)
- [Counter example](#counter-example)
- [Modern Java and JavaFX practices](#modern-java-and-javafx-practices)
- [Organizing a desktop application](#organizing-a-desktop-application)
- [UI design and accessibility](#ui-design-and-accessibility)
- [Concurrency and application lifecycle](#concurrency-and-application-lifecycle)
- [Project setup, testing, and distribution](#project-setup-testing-and-distribution)
- [Refactoring checklist](#refactoring-checklist)

## JavaFX basics

JavaFX is a Java toolkit for desktop user interfaces. A JavaFX application commonly includes:

- A **Stage**, usually a top-level window.
- A **Scene**, which holds the content displayed in a stage.
- A tree of **Nodes**: controls, shapes, images, and layout containers.
- The **JavaFX Application Thread**, which processes UI events and updates the scene graph.

JavaFX includes standard controls, layout panes, CSS styling, observable properties and bindings, FXML, animation, charts, and media APIs. JavaFX is distributed separately from the JDK in current Java releases, so projects declare JavaFX dependencies explicitly.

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

## UI design and accessibility

A desktop interface should work for more than the developer's machine and input device:

- Use layout panes and test at different window sizes and display scaling settings.
- Ensure controls can be reached and operated with a keyboard; provide sensible focus order and shortcuts where appropriate.
- Give controls meaningful accessible text, especially for icon-only buttons and custom controls.
- Do not communicate state using color alone. Include text, icons, or another distinguishable cue.
- Use clear labels, validation feedback, and confirmation for destructive actions.
- Support localization with resource bundles rather than embedding user-facing text throughout code. Allow for translated text to be longer.
- Use consistent spacing and typography, and check contrast in the chosen theme.

## Concurrency and application lifecycle

JavaFX event handlers and scene-graph updates run on the JavaFX Application Thread. Blocking that thread freezes input and painting. Move slow file, database, network, and CPU-heavy work to a background executor; return results to the UI thread safely. JavaFX `Task` and `Service` provide lifecycle and observable state support for common background operations.

Handle completion, cancellation, and failure explicitly. Show a useful message to the user and log technical details for diagnosis. Avoid creating unmanaged threads for every action, and avoid updating scene-graph nodes directly from a background thread.

Also consider lifecycle behavior: release resources when windows close, cancel work that is no longer needed, and avoid retaining references to discarded views through listeners or bindings. Use JavaFX animation and timers with care, and stop them when their owning screen is no longer active.

## Project setup, testing, and distribution

### Build and modules

Use Maven or Gradle to declare the JDK target, JavaFX modules, and any third-party libraries. JavaFX is not bundled with current JDK releases. The exact dependency configuration depends on the JavaFX version, build tool, operating system, and whether the project is modular.

A modular application commonly requires `javafx.controls`, and `javafx.fxml` when loading FXML. The application module should declare what it uses and exports or opens only the packages that need to be accessible. Follow the official OpenJFX setup guidance for the project's chosen versions and target platforms.

### Testing

- Unit-test domain rules and application services without launching JavaFX.
- Test view-model behavior, validation, and state transitions independently where practical.
- Add UI-level tests for key workflows, keyboard interaction, and regressions.
- Keep tests deterministic; isolate filesystem, network, and time-dependent behavior behind replaceable collaborators.

Not every project needs a large UI automation suite. Start with the behavior most likely to break or most important to users.

### Packaging

Running an application from an IDE is not the same as distributing it. Plan how users will install and launch it, which platforms are supported, and how the matching Java runtime and JavaFX libraries will be provided. Test packaged builds on the target operating systems; native packaging and runtime-image tools have platform-specific requirements.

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

## What this repository compares

The repository is intended to present the same desktop GUI feature in two implementations:

1. **Old implementation:** a straightforward or legacy-style version, with its limitations and trade-offs documented.
2. **New implementation:** a modern Java and JavaFX version, with clearer responsibilities and appropriate use of JavaFX capabilities.

Compare behavior, readability, testability, accessibility, responsiveness, and ease of change—not just line count or API age. The best implementation is the one that meets the application's needs while remaining understandable to the next person who has to maintain it.
