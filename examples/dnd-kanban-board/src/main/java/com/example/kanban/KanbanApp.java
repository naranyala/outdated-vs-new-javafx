package com.example.kanban;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Optional;
import java.util.UUID;

public class KanbanApp extends Application {
    private final KanbanBoard board = new KanbanBoard();
    private final HBox columns = new HBox(16);
    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        var title = new Label("Project board");
        title.getStyleClass().add("app-title");
        var hint = new Label("Drag a task to another column. Double-click a task to rename it.");
        var heading = new VBox(4, title, hint);
        heading.setPadding(new Insets(20, 20, 12, 20));

        columns.setPadding(new Insets(8, 20, 20, 20));
        columns.setAlignment(Pos.TOP_LEFT);
        var root = new BorderPane(new ScrollPane(columns));
        root.setTop(heading);
        var scene = new Scene(root, 1050, 680);
        var stylesheet = getClass().getResource("/kanban.css");
        if (stylesheet != null) scene.getStylesheets().add(stylesheet.toExternalForm());
        stage.setTitle("Drag-and-Drop Kanban Board");
        stage.setScene(scene);
        renderColumns();
        stage.show();
    }

    private void renderColumns() {
        columns.getChildren().clear();
        for (KanbanBoard.Column column : KanbanBoard.Column.values()) {
            var lane = new VBox(10);
            lane.getStyleClass().add("kanban-lane");
            lane.setMinWidth(280);
            lane.setPrefWidth(320);
            lane.setMaxWidth(Double.MAX_VALUE);
            lane.setMinHeight(500);
            lane.setOnDragEntered(event -> {
                if (event.getDragboard().hasString() && !lane.getStyleClass().contains("drop-target")) {
                    lane.getStyleClass().add("drop-target");
                }
                event.consume();
            });
            lane.setOnDragExited(event -> {
                lane.getStyleClass().remove("drop-target");
                event.consume();
            });
            lane.setOnDragOver(event -> {
                if (event.getGestureSource() != lane && event.getDragboard().hasString()) {
                    event.acceptTransferModes(TransferMode.MOVE);
                }
                event.consume();
            });
            lane.setOnDragDropped(event -> {
                boolean completed = false;
                if (event.getDragboard().hasString()) {
                    try {
                        completed = board.moveTask(UUID.fromString(event.getDragboard().getString()), column);
                    } catch (IllegalArgumentException ignored) {
                        completed = false;
                    }
                }
                event.setDropCompleted(completed);
                if (completed) renderColumns();
                event.consume();
            });

            var count = new Label(Integer.toString(board.tasksIn(column).size()));
            count.getStyleClass().add("task-count");
            var add = new Button("+");
            add.setAccessibleText("Add task to " + column.label());
            add.setOnAction(event -> addTask(column));
            var spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            var header = new HBox(8, new Label(column.label()), count, spacer, add);
            header.getStyleClass().add("lane-header");
            header.setAlignment(Pos.CENTER_LEFT);
            lane.getChildren().add(header);

            for (KanbanBoard.Task task : board.tasksIn(column)) lane.getChildren().add(createCard(task, column));
            HBox.setHgrow(lane, Priority.ALWAYS);
            columns.getChildren().add(lane);
        }
    }

    private HBox createCard(KanbanBoard.Task task, KanbanBoard.Column currentColumn) {
        var title = new Label(task.title());
        title.setWrapText(true);
        title.getStyleClass().add("task-title");
        HBox.setHgrow(title, Priority.ALWAYS);
        title.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) renameTask(task);
        });

        var rename = new Button("Edit");
        rename.setAccessibleText("Rename task: " + task.title());
        rename.setOnAction(event -> renameTask(task));
        var move = new Button("Move…");
        move.setAccessibleText("Move task: " + task.title());
        move.setOnAction(event -> chooseDestination(task, currentColumn));
        var delete = new Button("×");
        delete.setAccessibleText("Delete task: " + task.title());
        delete.setOnAction(event -> confirmDelete(task));
        var card = new HBox(8, title, move, rename, delete);
        card.getStyleClass().add("task-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(12));
        card.setOnDragDetected(event -> {
            var dragboard = card.startDragAndDrop(TransferMode.MOVE);
            var content = new ClipboardContent();
            content.putString(task.id().toString());
            dragboard.setContent(content);
            event.consume();
        });
        return card;
    }

    private void chooseDestination(KanbanBoard.Task task, KanbanBoard.Column currentColumn) {
        var destinations = java.util.Arrays.stream(KanbanBoard.Column.values())
                .filter(column -> column != currentColumn).toList();
        var dialog = new ChoiceDialog<>(destinations.get(0), destinations);
        dialog.initOwner(stage);
        dialog.setTitle("Move task");
        dialog.setHeaderText("Choose a destination for “" + task.title() + "”");
        dialog.setContentText("Move to:");
        dialog.showAndWait().ifPresent(destination -> {
            if (board.moveTask(task.id(), destination)) renderColumns();
        });
    }

    private void confirmDelete(KanbanBoard.Task task) {
        var alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete “" + task.title() + "”?", ButtonType.CANCEL, ButtonType.OK);
        alert.initOwner(stage);
        alert.setTitle("Delete task");
        alert.setHeaderText("This task will be removed from the board.");
        alert.showAndWait().filter(ButtonType.OK::equals).ifPresent(button -> {
            board.deleteTask(task.id());
            renderColumns();
        });
    }

    private void addTask(KanbanBoard.Column column) {
        var dialog = new TextInputDialog();
        dialog.initOwner(stage);
        dialog.setTitle("Add task");
        dialog.setHeaderText("Add a task to " + column.label());
        dialog.setContentText("Task title:");
        Optional<String> input = dialog.showAndWait();
        input.map(String::strip).filter(text -> !text.isEmpty()).ifPresent(text -> {
            board.addTask(column, text);
            renderColumns();
        });
    }

    private void renameTask(KanbanBoard.Task task) {
        var dialog = new TextInputDialog(task.title());
        dialog.initOwner(stage);
        dialog.setTitle("Rename task");
        dialog.setHeaderText("Edit task title");
        dialog.setContentText("Task title:");
        Optional<String> input = dialog.showAndWait();
        input.map(String::strip).filter(text -> !text.isEmpty()).ifPresent(text -> {
            board.renameTask(task.id(), text);
            renderColumns();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
