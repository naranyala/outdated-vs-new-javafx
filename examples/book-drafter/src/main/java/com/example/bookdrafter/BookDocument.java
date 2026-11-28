package com.example.bookdrafter;

import java.util.ArrayList;
import java.util.List;

/** Plain draft data, independent of JavaFX controls. */
public final class BookDocument {
    private String title = "Untitled Book";
    private final List<Chapter> chapters = new ArrayList<>();

    public BookDocument() {
        chapters.add(new Chapter("Chapter 1", ""));
    }

    public BookDocument(String title, List<Chapter> chapters) {
        setTitle(title);
        this.chapters.addAll(chapters);
        if (this.chapters.isEmpty()) this.chapters.add(new Chapter("Chapter 1", ""));
    }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        this.title = title == null || title.isBlank() ? "Untitled Book" : title.strip();
    }
    public List<Chapter> getChapters() { return List.copyOf(chapters); }
    public void addChapter(Chapter chapter) { chapters.add(chapter); }
    public boolean removeChapter(Chapter chapter) {
        if (chapters.size() <= 1) return false;
        return chapters.remove(chapter);
    }

    public int wordCount() {
        return chapters.stream().mapToInt(chapter -> countWords(chapter.getText())).sum();
    }

    private static int countWords(String text) {
        String trimmed = text == null ? "" : text.strip();
        return trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
    }

    public static final class Chapter {
        private String title;
        private String text;

        public Chapter(String title, String text) {
            setTitle(title);
            setText(text);
        }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title == null || title.isBlank() ? "Untitled Chapter" : title.strip(); }
        public String getText() { return text; }
        public void setText(String text) { this.text = text == null ? "" : text; }
        @Override public String toString() { return title; }
    }
}
