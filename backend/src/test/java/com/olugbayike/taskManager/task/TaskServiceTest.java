package com.olugbayike.taskManager.task;


import com.olugbayike.taskManager.exceptions.TaskNotFoundException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {
    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task mockTask;
    private Task mockUpdateTask;
    private Task mockUpdateTaskSpecifiedFields;

    @BeforeEach
    void init() {
        LocalDateTime currentTime = LocalDateTime.now();
        mockTask = new Task(
                1L,
                "Homework 1",
                "Learning JSON",
                TaskStatus.IN_PROGRESS,
                TaskPriority.MEDIUM,
                currentTime,
                LocalDateTime.parse("2026-11-25T15:41:00")
        );

        mockUpdateTask = new Task(
                1L,
                "Homework 1",
                "Learning Naive Bayes",
                TaskStatus.COMPLETED,
                TaskPriority.HIGH,
                currentTime,
                LocalDateTime.parse("2026-11-25T15:41:00")
        );
        mockUpdateTaskSpecifiedFields = new Task(
                1L,
                "Classwork 2",
                "Learning JSON",
                TaskStatus.IN_PROGRESS,
                TaskPriority.MEDIUM,
                currentTime,
                LocalDateTime.parse("2026-11-25T15:41:00")
        );
    }

    @Test
    public void findTaskById_WhenTaskExists_ReturnsTask(){
        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(mockTask));
        Assertions.assertThat(taskService.findTaskById(1L)).isEqualTo(Optional.of(mockTask));
    }

    @Test
    public void findTaskById_WhenTaskDoesNotExist_ReturnsEmptyOptional() {
        when(taskRepository.findById(1L))
                .thenReturn(Optional.empty());
        Assertions.assertThat(taskService.findTaskById(1L)).isEqualTo(Optional.empty());
    }

    @Test
    public void update_WhenTaskExists_ReturnTask() {
        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(mockTask));
        when(taskRepository.save(mockTask))
                .thenReturn(mockTask);
        Task result = taskService.update(
                1L,
                new TaskUpdateDto(
                        "Homework 1",
                        "Learning Naive Bayes",
                        TaskStatus.COMPLETED,
                        TaskPriority.HIGH,
                        LocalDateTime.parse("2026-11-25T15:41:00")
                )
        );

        Assertions.assertThat(
            result.getTitle()
        ).isEqualTo(mockUpdateTask.getTitle());
//        assertEquals(mockUpdateTask, result);
        assertEquals(mockUpdateTask.getDescription(), result.getDescription());
        assertEquals(mockUpdateTask.getStatus(), result.getStatus());
        assertEquals(mockUpdateTask.getPriority(), result.getPriority());
        assertEquals(mockUpdateTask.getDueDate(), result.getDueDate());
    }

    @Test
    public void update_WhenTaskDoesNotExist_ReturnTaskNotFoundException() {
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        Throwable exception = assertThrows(
                TaskNotFoundException.class,
                () -> {
                    taskService.update(
                            1L,
                            new TaskUpdateDto(
                                    "Homework 1",
                                    "Learning Naive Bayes",
                                    TaskStatus.COMPLETED,
                                    TaskPriority.HIGH,
                                    LocalDateTime.parse("2026-11-25T15:41:00")
                            )
                    );
                }
        );
        assertEquals("Task not found with ID: 1", exception.getMessage());
    }

    @Test
    public void update_WhenSpecifiedFieldsChange_UnspecifiedFieldsRemainUnchanged() {
        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(mockTask));
        when(taskRepository.save(mockTask))
                .thenReturn(mockTask);

        Task result = taskService.update(
                1L,
                new TaskUpdateDto(
                        "Classwork 2",
                        null,
                        null,
                        null,
                        null
                )
        );

        assertEquals("Classwork 2", result.getTitle());
        assertEquals(mockTask.getDescription(), result.getDescription());
        assertEquals(mockTask.getStatus(), result.getStatus());
        assertEquals(mockTask.getPriority(), result.getPriority());
        assertEquals(mockTask.getDueDate(), result.getDueDate());
        assertEquals(mockTask.getCreationDate(), result.getCreationDate());
    }
}
