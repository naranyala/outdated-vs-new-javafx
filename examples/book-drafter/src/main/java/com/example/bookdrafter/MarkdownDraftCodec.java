package com.example.bookdrafter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the app's simple Markdown convention: one H1 title and H2 chapters. */
public final class MarkdownDraftCodec {
    private MarkdownDraftCodec() { }

    public static void write(BookDocument document, Path path) throws IOException {
        StringBuilder markdown = new StringBuilder("# ").append(document.getTitle()).append("\n\n");
        for (BookDocument.Chapter chapter : document.getChapters()) {
            markdown.append("## ").append(chapter.getTitle()).append("\n\n");
            if (!chapter.getText().isEmpty()) markdown.append(chapter.getText()).append("\n");
            markdown.append("\n");
        }
        Files.writeString(path, markdown.toString(), StandardCharsets.UTF_8);
    }

    public static BookDocument read(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        String title = "Untitled Book";
        List<BookDocument.Chapter> chapters = new ArrayList<>();
        String chapterTitle = null;
        StringBuilder body = new StringBuilder();
        boolean foundBookTitle = false;

        for (String line : lines) {
            if (!foundBookTitle && line.startsWith("# ")) {
                title = line.substring(2).strip();
                foundBookTitle = true;
            } else if (line.startsWith("## ")) {
                if (chapterTitle != null) chapters.add(new BookDocument.Chapter(chapterTitle, trimTrailingNewlines(body)));
                chapterTitle = line.substring(3).strip();
                body.setLength(0);
            } else if (chapterTitle != null) {
                body.append(line).append('\n');
            }
        }
        if (chapterTitle != null) chapters.add(new BookDocument.Chapter(chapterTitle, trimTrailingNewlines(body)));
        if (chapters.isEmpty()) throw new IOException("No chapter headings (## ...) were found in this Markdown draft.");
        return new BookDocument(title, chapters);
    }

    private static String trimTrailingNewlines(StringBuilder text) {
        int start = 0;
        int end = text.length();
        // Blank lines separating a Markdown heading from its body are syntax,
        // not leading whitespace in the chapter text.
        while (start < end && text.charAt(start) == '\n') start++;
        while (end > start && text.charAt(end - 1) == '\n') end--;
        return text.substring(start, end);
    }
}
