package com.example.bookdrafter;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

public class BookDraftApp extends Application {
    private final ListView<BookDocument.Chapter> chapterList = new ListView<>();
    private final TextField bookTitle = new TextField();
    private final TextField chapterTitle = new TextField();
    private final TextArea chapterText = new TextArea();
    private final Label status = new Label();
    private BookDocument document = new BookDocument();
    private Stage stage;
    private Path currentFile;
    private boolean updatingView;
    private boolean dirty;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        chapterList.setAccessibleText("Book chapters");
        chapterList.setPrefWidth(220);
        chapterText.setWrapText(true);
        chapterText.setPromptText("Start writing this chapter...");
        chapterText.setAccessibleText("Chapter draft text");

        var newDraft = new Button("New");
        var open = new Button("Open…");
        var save = new Button("Save");
        var saveAs = new Button("Save As…");
        var add = new Button("Add chapter");
        var remove = new Button("Remove chapter");
        newDraft.setOnAction(event -> newDraft());
        open.setOnAction(event -> openDraft());
        save.setOnAction(event -> saveDraft());
        saveAs.setOnAction(event -> saveAs());
        add.setOnAction(event -> addChapter());
        remove.setOnAction(event -> removeChapter());

        var fileActions = new HBox(8, newDraft, open, save, saveAs);
        var titleRow = new HBox(8, new Label("Book title"), bookTitle, fileActions);
        HBox.setHgrow(bookTitle, Priority.ALWAYS);
        var chapterActions = new HBox(8, add, remove);
        var sidebar = new VBox(8, new Label("Chapters"), chapterList, chapterActions);
        sidebar.setPadding(new Insets(12));
        VBox.setVgrow(chapterList, Priority.ALWAYS);

        var editor = new VBox(8, new Label("Chapter title"), chapterTitle, chapterText);
        editor.setPadding(new Insets(12));
        VBox.setVgrow(chapterText, Priority.ALWAYS);
        var content = new BorderPane(editor);
        content.setLeft(sidebar);
        content.setTop(titleRow);
        content.setBottom(status);
        BorderPane.setMargin(titleRow, new Insets(12, 12, 0, 12));
        BorderPane.setMargin(status, new Insets(0, 12, 12, 12));

        bookTitle.textProperty().addListener((observable, oldValue, value) -> {
            if (!updatingView) {
                document.setTitle(value);
                markDirty();
            }
            updateStatus();
        });
        chapterList.getSelectionModel().selectedItemProperty().addListener((observable, oldChapter, newChapter) -> showChapter(newChapter));
        chapterTitle.textProperty().addListener((observable, oldValue, value) -> {
            var selected = chapterList.getSelectionModel().getSelectedItem();
            if (!updatingView && selected != null) {
                selected.setTitle(value);
                chapterList.refresh();
                markDirty();
            }
            updateStatus();
        });
        chapterText.textProperty().addListener((observable, oldValue, value) -> {
            var selected = chapterList.getSelectionModel().getSelectedItem();
            if (!updatingView && selected != null) {
                selected.setText(value);
                markDirty();
            }
            updateStatus();
        });

        stage.setOnCloseRequest(this::handleCloseRequest);
        stage.setScene(new Scene(content, 1000, 680));
        displayDocument(document, null);
        stage.show();
    }

    private void displayDocument(BookDocument next, Path path) {
        updatingView = true;
        document = next;
        currentFile = path;
        bookTitle.setText(document.getTitle());
        chapterList.getItems().setAll(document.getChapters());
        chapterList.getSelectionModel().selectFirst();
        updatingView = false;
        showChapter(chapterList.getSelectionModel().getSelectedItem());
        dirty = false;
        updateStatus();
        updateWindowTitle();
    }

    private void showChapter(BookDocument.Chapter chapter) {
        updatingView = true;
        chapterTitle.setText(chapter == null ? "" : chapter.getTitle());
        chapterText.setText(chapter == null ? "" : chapter.getText());
        chapterText.setDisable(chapter == null);
        chapterTitle.setDisable(chapter == null);
        updatingView = false;
    }

    private void newDraft() {
        if (!confirmContinue()) return;
        displayDocument(new BookDocument(), null);
    }

    private void addChapter() {
        var chapter = new BookDocument.Chapter("Chapter " + (document.getChapters().size() + 1), "");
        document.addChapter(chapter);
        chapterList.getItems().add(chapter);
        chapterList.getSelectionModel().select(chapter);
        chapterTitle.requestFocus();
        chapterTitle.selectAll();
        markDirty();
    }

    private void removeChapter() {
        var selected = chapterList.getSelectionModel().getSelectedItem();
        if (selected == null || document.getChapters().size() <= 1) return;
        int index = chapterList.getSelectionModel().getSelectedIndex();
        if (!document.removeChapter(selected)) return;
        chapterList.getItems().remove(selected);
        chapterList.getSelectionModel().select(Math.max(0, Math.min(index, chapterList.getItems().size() - 1)));
        markDirty();
    }

    private void openDraft() {
        File file = chooser("Open Markdown draft").showOpenDialog(stage);
        if (file == null || !confirmContinue()) return;
        try {
            BookDocument loaded = MarkdownDraftCodec.read(file.toPath());
            displayDocument(loaded, file.toPath());
        } catch (IOException | RuntimeException exception) {
            showError("Could not open draft", exception);
        }
    }

    private boolean saveDraft() {
        if (currentFile == null) return saveAs();
        return writeDraft(currentFile);
    }

    private boolean saveAs() {
        File file = chooser("Save Markdown draft").showSaveDialog(stage);
        if (file == null) return false;
        Path path = file.toPath();
        if (!path.getFileName().toString().toLowerCase().endsWith(".md")) {
            path = path.resolveSibling(path.getFileName() + ".md");
        }
        return writeDraft(path);
    }

    private boolean writeDraft(Path path) {
        try {
            MarkdownDraftCodec.write(document, path);
            currentFile = path;
            dirty = false;
            updateStatus();
            updateWindowTitle();
            return true;
        } catch (IOException | RuntimeException exception) {
            showError("Could not save draft", exception);
            return false;
        }
    }

    private boolean confirmContinue() {
        if (!dirty) return true;
        ButtonType save = new ButtonType("Save");
        ButtonType discard = new ButtonType("Discard");
        ButtonType cancel = new ButtonType("Cancel");
        var alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Save changes to this draft before continuing?", save, discard, cancel);
        alert.initOwner(stage);
        alert.setTitle("Unsaved changes");
        alert.setHeaderText("This draft has unsaved changes.");
        Optional<ButtonType> choice = alert.showAndWait();
        if (choice.isEmpty() || choice.get() == cancel) return false;
        return choice.get() == discard || saveDraft();
    }

    private void handleCloseRequest(WindowEvent event) {
        if (!confirmContinue()) event.consume();
    }

    private FileChooser chooser(String title) {
        var chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Markdown files", "*.md"));
        if (currentFile != null && currentFile.getParent() != null && currentFile.getParent().toFile().isDirectory()) {
            chooser.setInitialDirectory(currentFile.getParent().toFile());
            chooser.setInitialFileName(currentFile.getFileName().toString());
        }
        return chooser;
    }

    private void showError(String title, Exception exception) {
        var alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(stage);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(exception.getMessage() == null ? exception.toString() : exception.getMessage());
        alert.showAndWait();
    }

    private void markDirty() {
        dirty = true;
        updateStatus();
        updateWindowTitle();
    }

    private void updateStatus() {
        status.setText(document.wordCount() + " words" + (dirty ? " • Unsaved changes" : ""));
    }

    private void updateWindowTitle() {
        String name = currentFile == null ? document.getTitle() : currentFile.getFileName().toString();
        stage.setTitle("Book Drafter — " + name + (dirty ? " *" : ""));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
