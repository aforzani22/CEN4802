package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskSummaryTest {

    @Test
    void emptyListHasZeroCounts() {
        TaskController controller = new TaskController();
        assertEquals(new TaskController.TaskSummary(0, 0, 0), controller.getSummary());
    }

    @Test
    void summaryTracksTaskCreation() {
        TaskController controller = new TaskController();
        controller.createTask(new TaskController.TaskRequest("First task"));
        controller.createTask(new TaskController.TaskRequest("Second task"));
        assertEquals(new TaskController.TaskSummary(2, 0, 2), controller.getSummary());
    }

    @Test
    void summaryTracksCompletionAndUndo() {
        TaskController controller = new TaskController();
        Task first = controller.createTask(new TaskController.TaskRequest("First task"));
        controller.createTask(new TaskController.TaskRequest("Second task"));

        controller.toggleTask(first.getId());
        assertEquals(new TaskController.TaskSummary(2, 1, 1), controller.getSummary());

        controller.toggleTask(first.getId());
        assertEquals(new TaskController.TaskSummary(2, 0, 2), controller.getSummary());
    }

    @Test
    void summaryTracksClearingAndDeletingTasks() {
        TaskController controller = new TaskController();
        Task first = controller.createTask(new TaskController.TaskRequest("Completed task"));
        Task second = controller.createTask(new TaskController.TaskRequest("Pending task"));
        controller.toggleTask(first.getId());

        assertEquals(1, controller.clearCompletedTasks());
        assertEquals(new TaskController.TaskSummary(1, 0, 1), controller.getSummary());

        controller.deleteTask(second.getId());
        assertEquals(new TaskController.TaskSummary(0, 0, 0), controller.getSummary());
    }
}
