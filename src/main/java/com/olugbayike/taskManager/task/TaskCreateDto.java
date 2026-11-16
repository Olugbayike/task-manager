package com.olugbayike.taskManager.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@Setter
@Getter
public class TaskCreateDto {
    @NotBlank(message = "Title can't be empty")
    @Size(max=150, message = "Title is more than 150 characters")
    private String title;

    private String description;

    private TaskStatus status;

    private TaskPriority priority;

    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Future(message = "Due date must be in the future")
    private LocalDateTime dueDate;

    public TaskCreateDto(String title, String description, TaskStatus status, TaskPriority priority, LocalDateTime dueDate) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
    }
}
