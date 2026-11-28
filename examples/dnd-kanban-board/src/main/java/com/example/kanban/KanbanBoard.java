package com.example.kanban;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Board state and task operations independent of JavaFX. */
public final class KanbanBoard {
    public enum Column {
        TODO("To do"), IN_PROGRESS("In progress"), DONE("Done");
        private final String label;
        Column(String label) { this.label = label; }
        public String label() { return label; }
        @Override public String toString() { return label; }
    }

    public record Task(UUID id, String title) { }

    private final Map<Column, List<Task>> tasks = new EnumMap<>(Column.class);

    public KanbanBoard() {
        for (Column column : Column.values()) tasks.put(column, new ArrayList<>());
        addTask(Column.TODO, "Sketch the first board");
        addTask(Column.IN_PROGRESS, "Build a JavaFX example");
        addTask(Column.DONE, "Create the project");
    }

    public List<Task> tasksIn(Column column) { return List.copyOf(tasks.get(column)); }

    public Task addTask(Column column, String title) {
        String cleaned = normalize(title);
        Task task = new Task(UUID.randomUUID(), cleaned);
        tasks.get(column).add(task);
        return task;
    }

    public boolean renameTask(UUID id, String title) {
        String cleaned = normalize(title);
        for (Column column : Column.values()) {
            List<Task> lane = tasks.get(column);
            for (int i = 0; i < lane.size(); i++) {
                Task task = lane.get(i);
                if (task.id().equals(id)) {
                    lane.set(i, new Task(id, cleaned));
                    return true;
                }
            }
        }
        return false;
    }

    public boolean deleteTask(UUID id) {
        return tasks.values().stream().anyMatch(lane -> lane.removeIf(task -> task.id().equals(id)));
    }

    public boolean moveTask(UUID id, Column destination) {
        for (Column source : Column.values()) {
            List<Task> sourceLane = tasks.get(source);
            for (int i = 0; i < sourceLane.size(); i++) {
                Task task = sourceLane.get(i);
                if (task.id().equals(id)) {
                    if (source == destination) return true;
                    sourceLane.remove(i);
                    tasks.get(destination).add(task);
                    return true;
                }
            }
        }
        return false;
    }

    public Optional<Column> columnOf(UUID id) {
        return tasks.entrySet().stream()
                .filter(entry -> entry.getValue().stream().anyMatch(task -> task.id().equals(id)))
                .map(Map.Entry::getKey)
                .findFirst();
    }

    private static String normalize(String title) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Task title cannot be blank.");
        return title.strip();
    }
}
