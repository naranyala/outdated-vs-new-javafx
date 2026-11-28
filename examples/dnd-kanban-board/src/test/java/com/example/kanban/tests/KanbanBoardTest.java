package com.example.kanban.tests;

import com.example.kanban.KanbanBoard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class KanbanBoardTest {
    @Test
    void movesTaskBetweenColumnsWithoutChangingItsIdentity() {
        var board = new KanbanBoard();
        var task = board.tasksIn(KanbanBoard.Column.TODO).get(0);

        assertTrue(board.moveTask(task.id(), KanbanBoard.Column.IN_PROGRESS));
        assertTrue(board.tasksIn(KanbanBoard.Column.TODO).stream().noneMatch(item -> item.id().equals(task.id())));
        assertTrue(board.tasksIn(KanbanBoard.Column.IN_PROGRESS).stream()
                .anyMatch(item -> item.id().equals(task.id()) && item.title().equals(task.title())));
        assertEquals(KanbanBoard.Column.IN_PROGRESS, board.columnOf(task.id()).orElseThrow());
    }

    @Test
    void renamesAndDeletesTasksByStableId() {
        var board = new KanbanBoard();
        var task = board.tasksIn(KanbanBoard.Column.TODO).get(0);

        assertTrue(board.renameTask(task.id(), "  Write tests  "));
        assertEquals("Write tests", board.tasksIn(KanbanBoard.Column.TODO).get(0).title());
        assertTrue(board.deleteTask(task.id()));
        assertTrue(board.columnOf(task.id()).isEmpty());
    }

    @Test
    void rejectsBlankTitlesAndUnknownTaskIds() {
        var board = new KanbanBoard();
        assertThrows(IllegalArgumentException.class,
                () -> board.addTask(KanbanBoard.Column.TODO, "  "));
        assertFalse(board.moveTask(java.util.UUID.randomUUID(), KanbanBoard.Column.DONE));
    }
}
