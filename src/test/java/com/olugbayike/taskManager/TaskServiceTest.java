package com.olugbayike.taskManager;


import com.olugbayike.taskManager.task.*;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

    @BeforeEach
    void init() {
        mockTask = new Task(
                1L,
                "Homework 1",
                "Learning JSON",
                TaskStatus.IN_PROGRESS,
                TaskPriority.MEDIUM,
                LocalDateTime.now(),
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
}
