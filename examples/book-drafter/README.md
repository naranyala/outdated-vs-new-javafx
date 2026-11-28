# Book Drafter

A small JavaFX app for organizing a book draft into chapters and editing chapter text. It demonstrates an intentionally simple separation between a JavaFX-independent document model, a Markdown codec, and the JavaFX application.

## Features

- Edit a book title and chapter titles.
- Add and remove chapters (at least one chapter is kept).
- Draft text in the selected chapter and see a live word count.
- Open, save, and save as Markdown drafts; the current file and unsaved state are shown.
- Confirm before discarding unsaved edits when opening, starting a new draft, or closing.

The Markdown format uses one `#` heading for the book title and `##` headings for chapters. Text before the first chapter heading is ignored. Every line beginning with `## ` is treated as a chapter boundary, including one inside prose; use a different Markdown structure if the draft needs literal second-level headings in chapter text. Files without any chapter headings are rejected with an error.

## Requirements and run

- JDK 17 or newer
- Maven 3.8 or newer

From this directory:

```sh
mvn javafx:run
```

Run the model and Markdown codec tests with:

```sh
mvn test
```

## Project structure

```text
pom.xml
src/main/java/module-info.java
src/main/java/com/example/bookdrafter/BookDocument.java
src/main/java/com/example/bookdrafter/MarkdownDraftCodec.java
src/main/java/com/example/bookdrafter/BookDraftApp.java
```
