package com.example.bookdrafter.tests;

import com.example.bookdrafter.BookDocument;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BookDocumentTest {
    @Test
    void documentAlwaysStartsWithAtLeastOneChapter() {
        var document = new BookDocument("Draft", List.of());

        assertEquals(1, document.getChapters().size());
        assertFalse(document.removeChapter(document.getChapters().get(0)));
    }

    @Test
    void normalizesBlankTitles() {
        var chapter = new BookDocument.Chapter("  ", "text");
        var document = new BookDocument(" ", List.of(chapter));

        assertEquals("Untitled Book", document.getTitle());
        assertEquals("Untitled Chapter", chapter.getTitle());
    }

    @Test
    void wordCountCountsChapterBodyWordsOnly() {
        var document = new BookDocument("My Book", List.of(
                new BookDocument.Chapter("Chapter 1", "  one two\nthree "),
                new BookDocument.Chapter("Chapter 2", "four")
        ));

        assertEquals(4, document.wordCount());
    }

    @Test
    void returnsAnImmutableChapterSnapshot() {
        var document = new BookDocument();
        assertThrows(UnsupportedOperationException.class,
                () -> document.getChapters().clear());
    }
}
