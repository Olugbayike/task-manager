package com.olugbayike.taskManager.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.olugbayike.taskManager.user.User;
import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description= "The unique task title", example = "Task 1")
    private String title;

    @Schema(description= "A detailed description of the task", example = "Clean the room")
    private String description;

    @Schema(description= "The current status of the task", example = "TODO")
    private TaskStatus status;

    @Schema(description= "The priority assigned to the task", example = "HIGH")
    private TaskPriority priority;


    @Schema(description= "The date and time the task is due", example = "2026-12-04 10:30:00")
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
