package com.example.bookdrafter.tests;

import com.example.bookdrafter.BookDocument;
import com.example.bookdrafter.MarkdownDraftCodec;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MarkdownDraftCodecTest {
    @TempDir Path tempDir;

    @Test
    void roundTripsTitleChaptersAndMultilineText() throws IOException {
        var document = new BookDocument("The Draft", List.of(
                new BookDocument.Chapter("First", "Opening paragraph.\nSecond paragraph."),
                new BookDocument.Chapter("Second", "A final thought.")
        ));
        Path file = tempDir.resolve("draft.md");

        MarkdownDraftCodec.write(document, file);
        var loaded = MarkdownDraftCodec.read(file);

        assertEquals("The Draft", loaded.getTitle());
        assertEquals(2, loaded.getChapters().size());
        assertEquals("First", loaded.getChapters().get(0).getTitle());
        assertEquals("Opening paragraph.\nSecond paragraph.", loaded.getChapters().get(0).getText());
        assertEquals("A final thought.", loaded.getChapters().get(1).getText());
    }

    @Test
    void rejectsMarkdownWithoutChapterHeadings() throws IOException {
        Path file = tempDir.resolve("empty.md");
        Files.writeString(file, "# A title\n\nSome text, but no chapter heading.\n");

        IOException error = assertThrows(IOException.class, () -> MarkdownDraftCodec.read(file));
        assertTrue(error.getMessage().contains("No chapter headings"));
    }

    @Test
    void treatsSecondLevelHeadingsAsChapterBoundaries() throws IOException {
        Path file = tempDir.resolve("chapters.md");
        Files.writeString(file, "# Book\n\n## One\nText\n## Two\nMore\n");

        var loaded = MarkdownDraftCodec.read(file);
        assertEquals(List.of("One", "Two"), loaded.getChapters().stream().map(BookDocument.Chapter::getTitle).toList());
        assertEquals("Text", loaded.getChapters().get(0).getText());
    }
}
