package com.example.mindmap;

import javafx.application.Application;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.AccessibleRole;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MindMapApp extends Application {
    private final Pane canvas = new Pane();
    private final List<MindNode> nodes = new ArrayList<>();
    private final List<Connection> connections = new ArrayList<>();
    private MindNode selected;
    private final SimpleBooleanProperty hasSelection = new SimpleBooleanProperty(false);
    private final SimpleBooleanProperty canAddSibling = new SimpleBooleanProperty(false);
    private final SimpleBooleanProperty canDeleteSelection = new SimpleBooleanProperty(false);
    private int nextId = 1;

    @Override
    public void start(Stage stage) {
        canvas.setMinSize(600, 400);
        canvas.setStyle("-fx-background-color: #f7f8fc;");

        var addRoot = new Button("New mind map");
        var addTopic = new Button("Add topic");
        var addChild = new Button("Add child");
        var addSibling = new Button("Add sibling");
        var delete = new Button("Delete node");
        addTopic.disableProperty().bind(hasSelection.not());
        addChild.disableProperty().bind(hasSelection.not());
        addSibling.disableProperty().bind(canAddSibling.not());
        delete.disableProperty().bind(canDeleteSelection.not());

        addRoot.setOnAction(event -> resetMap());
        addTopic.setOnAction(event -> createTopic());
        addChild.setOnAction(event -> createChild());
        addSibling.setOnAction(event -> createSibling());
        delete.setOnAction(event -> deleteSelected());

        var toolbar = new HBox(8, addRoot, addTopic, addChild, addSibling, delete);
        toolbar.setPadding(new Insets(12));
        toolbar.setAlignment(Pos.CENTER_LEFT);

        var instructions = new Label("Select a node to add topics. Drag to arrange; double-click a node to rename.");
        instructions.setText(instructions.getText() + " Use arrow keys to navigate; Alt+arrows to move the focused node.");
        instructions.setPadding(new Insets(8, 12, 12, 12));

        var layout = new BorderPane(canvas, toolbar, null, instructions, null);
        var scene = new Scene(layout, 900, 600);
        scene.getAccelerators().put(new javafx.scene.input.KeyCodeCombination(
                javafx.scene.input.KeyCode.ENTER, javafx.scene.input.KeyCombination.CONTROL_DOWN), this::createChild);
        scene.getAccelerators().put(new javafx.scene.input.KeyCodeCombination(
                javafx.scene.input.KeyCode.ENTER, javafx.scene.input.KeyCombination.CONTROL_DOWN,
                javafx.scene.input.KeyCombination.SHIFT_DOWN), this::createSibling);
        scene.getAccelerators().put(new javafx.scene.input.KeyCodeCombination(
                javafx.scene.input.KeyCode.DELETE), this::deleteSelected);
        scene.getAccelerators().put(new javafx.scene.input.KeyCodeCombination(
                javafx.scene.input.KeyCode.F2), this::renameSelected);
        var stylesheet = getClass().getResource("/mindmap.css");
        if (stylesheet != null) scene.getStylesheets().add(stylesheet.toExternalForm());
        stage.setTitle("Mind Map - JavaFX Example");
        stage.setScene(scene);
        stage.show();

        createRoot("Main idea");
    }

    private void resetMap() {
        canvas.getChildren().clear();
        nodes.clear();
        connections.clear();
        nextId = 1;
        selected = null;
        hasSelection.set(false);
        canAddSibling.set(false);
        canDeleteSelection.set(false);
        createRoot("Main idea");
    }

    private void createRoot(String title) {
        var node = new MindNode(title, null, 350, 240);
        nodes.add(node);
        canvas.getChildren().add(node.view);
        select(node);
    }

    private void createTopic() {
        if (selected == null) return;
        var root = nodes.stream().filter(node -> node.parent == null).findFirst().orElse(selected);
        addNode("Topic " + nextId++, root, findFreePosition(root.view.getLayoutX(), root.view.getLayoutY() + 150));
    }

    private void createChild() {
        if (selected == null) return;
        addNode("Idea " + nextId++, selected,
                findFreePosition(selected.view.getLayoutX() + 220, selected.view.getLayoutY()));
    }

    private void createSibling() {
        if (selected == null || selected.parent == null) return;
        MindNode parent = selected.parent;
        addNode("Topic " + nextId++, parent,
                findFreePosition(selected.view.getLayoutX(), selected.view.getLayoutY() + 110));
    }

    private Point2D findFreePosition(double preferredX, double preferredY) {
        final double stepX = 190;
        final double stepY = 100;
        for (int ring = 0; ring < 30; ring++) {
            for (int offset = -ring; offset <= ring; offset++) {
                double x = Math.max(12, preferredX + offset * stepX);
                double y = Math.max(12, preferredY + ring * stepY);
                if (isFree(x, y)) return new Point2D(x, y);
                if (ring > 0) {
                    y = Math.max(12, preferredY - ring * stepY);
                    if (isFree(x, y)) return new Point2D(x, y);
                }
            }
        }
        return new Point2D(preferredX, preferredY + nodes.size() * stepY);
    }

    private boolean isFree(double x, double y) {
        return nodes.stream().noneMatch(node ->
                Math.abs(node.view.getLayoutX() - x) < 180
                        && Math.abs(node.view.getLayoutY() - y) < 75);
    }

    private void deleteSelected() {
        if (selected == null || selected.parent == null) return;
        MindNode fallback = selected.parent;
        var removing = new ArrayList<MindNode>();
        collectDescendants(selected, removing);
        removing.add(selected);
        for (var connection : new ArrayList<>(connections)) {
            if (removing.contains(connection.from) || removing.contains(connection.to)) {
                canvas.getChildren().remove(connection.line);
                connections.remove(connection);
            }
        }
        for (var node : removing) {
            canvas.getChildren().remove(node.view);
            nodes.remove(node);
        }
        select(fallback);
    }

    private void collectDescendants(MindNode parent, List<MindNode> result) {
        for (var child : new ArrayList<>(nodes)) {
            if (child.parent == parent) {
                collectDescendants(child, result);
                result.add(child);
            }
        }
    }

    private void renameSelected() {
        if (selected != null) selected.rename();
    }

    private void addNode(String title, MindNode parent, Point2D position) {
        addNode(title, parent, position.getX(), position.getY());
    }

    private void addNode(String title, MindNode parent, double x, double y) {
        var node = new MindNode(title, parent, x, y);
        nodes.add(node);
        canvas.getChildren().add(node.view);
        var connection = new Connection(parent, node);
        connections.add(connection);
        canvas.getChildren().add(0, connection.line);
        select(node);
    }

    private void select(MindNode node) {
        selected = node;
        hasSelection.set(node != null);
        canAddSibling.set(node != null && node.parent != null);
        canDeleteSelection.set(node != null && node.parent != null);
        for (var item : nodes) {
            item.view.getStyleClass().setAll(item == selected
                    ? List.of("mind-node", "selected")
                    : List.of("mind-node"));
        }
        if (node != null) node.view.requestFocus();
    }

    private void handleNodeKey(MindNode node, KeyEvent event) {
        if (event.isAltDown()) {
            double step = event.isShiftDown() ? 30 : 10;
            switch (event.getCode()) {
                case LEFT -> node.view.setLayoutX(Math.max(0, node.view.getLayoutX() - step));
                case RIGHT -> node.view.setLayoutX(node.view.getLayoutX() + step);
                case UP -> node.view.setLayoutY(Math.max(0, node.view.getLayoutY() - step));
                case DOWN -> node.view.setLayoutY(node.view.getLayoutY() + step);
                default -> { return; }
            }
            event.consume();
            return;
        }

        MindNode destination = switch (event.getCode()) {
            case UP -> node.parent;
            case DOWN -> nodes.stream().filter(candidate -> candidate.parent == node).findFirst().orElse(null);
            case LEFT, RIGHT -> sibling(node, event.getCode() == KeyCode.RIGHT ? 1 : -1);
            default -> null;
        };
        if (destination != null) {
            select(destination);
            event.consume();
        }
    }

    private MindNode sibling(MindNode node, int direction) {
        if (node.parent == null) return null;
        var siblings = nodes.stream().filter(candidate -> candidate.parent == node.parent).toList();
        int index = siblings.indexOf(node) + direction;
        return index >= 0 && index < siblings.size() ? siblings.get(index) : null;
    }

    private final class MindNode {
        private final MindNode parent;
        private final StackPane view = new StackPane();
        private final Label label;

        private MindNode(String title, MindNode parent, double x, double y) {
            this.parent = parent;
            this.label = new Label(title);
            label.setWrapText(true);
            label.setMaxWidth(150);
            label.setAlignment(Pos.CENTER);
            view.getStyleClass().add("mind-node");
            view.setAlignment(Pos.CENTER);
            view.setPadding(new Insets(12, 18, 12, 18));
            view.getChildren().add(label);
            view.setLayoutX(x);
            view.setLayoutY(y);
            view.setFocusTraversable(true);
            view.setAccessibleRole(AccessibleRole.BUTTON);
            view.setAccessibleText("Mind map node: " + title);
            view.setAccessibleHelp(parent == null
                    ? "Root node. Use arrow keys to navigate; Alt+arrows to move."
                    : "Use arrow keys to navigate; Alt+arrows to move. Press F2 to rename or Delete to remove this node and its descendants.");
            view.setOnKeyPressed(event -> handleNodeKey(this, event));
            view.setOnMousePressed(event -> {
                select(this);
                Point2D point = canvas.sceneToLocal(event.getSceneX(), event.getSceneY());
                dragOffset = new Point2D(point.getX() - view.getLayoutX(), point.getY() - view.getLayoutY());
                event.consume();
            });
            view.setOnMouseDragged(event -> {
                Point2D point = canvas.sceneToLocal(event.getSceneX(), event.getSceneY());
                view.setLayoutX(Math.max(0, point.getX() - dragOffset.getX()));
                view.setLayoutY(Math.max(0, point.getY() - dragOffset.getY()));
                event.consume();
            });
            view.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) rename();
                event.consume();
            });
        }

        private Point2D dragOffset = Point2D.ZERO;

        private void rename() {
            var dialog = new TextInputDialog(label.getText());
            dialog.setTitle("Rename mind map node");
            dialog.setHeaderText("Enter a new title");
            dialog.setContentText("Title:");
            Optional<String> result = dialog.showAndWait();
            result.map(String::strip).filter(text -> !text.isEmpty()).ifPresent(text -> {
                label.setText(text);
                view.setAccessibleText("Mind map node: " + text);
            });
        }
    }

    private final class Connection {
        private final MindNode from;
        private final MindNode to;
        private final Line line = new Line();

        private Connection(MindNode from, MindNode to) {
            this.from = from;
            this.to = to;
            line.getStyleClass().add("connection");
            line.setStrokeWidth(2);
            line.setStrokeLineCap(StrokeLineCap.ROUND);
            line.setMouseTransparent(true);
            line.startXProperty().bind(from.view.layoutXProperty().add(from.view.widthProperty().divide(2)));
            line.startYProperty().bind(from.view.layoutYProperty().add(from.view.heightProperty().divide(2)));
            line.endXProperty().bind(to.view.layoutXProperty().add(to.view.widthProperty().divide(2)));
            line.endYProperty().bind(to.view.layoutYProperty().add(to.view.heightProperty().divide(2)));
        }
    }

    @Override
    public void stop() {
        // No background resources are used by this minimal example.
    }

    public static void main(String[] args) {
        launch(args);
    }
}
