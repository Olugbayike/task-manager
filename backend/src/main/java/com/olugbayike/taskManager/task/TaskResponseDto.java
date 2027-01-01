package com.olugbayike.taskManager.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.olugbayike.taskManager.user.User;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponseDto {
    @Schema(description= "The unique task ID", example = "12")
    private Long id;

    @Schema(description= "The unique task title", example = "Task 1")
    private String title;

    @Schema(description= "A detailed description of the task", example = "Clean the room")
    private String description;

    @Schema(description= "The current status of the task", example = "TODO")
    private TaskStatus status;

    @Schema(description= "The priority assigned to the task", example = "HIGH")
    private TaskPriority priority;

    @Schema(description= "The date and time the task was created", example = "2026-12-04 10:30:00")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime creationDate;

    @Schema(description= "The date and time the task is due", example = "2026-12-04 10:30:00")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueDate;

    @Schema(description= "The unique Id of the user that created the task", example = "john")
    private Long userId;

//    public TaskResponseDto(Long id, String title, String description, TaskStatus status, TaskPriority priority, LocalDateTime creationDate, LocalDateTime dueDate) {
//        this.id = id;
//        this.title = title;
//        this.description = description;
//        this.status = status;
//        this.priority = priority;
//        this.creationDate = creationDate;
//        this.dueDate = dueDate;
//    }

    public static TaskResponseDto fromEntity(Task task) {
        return new TaskResponseDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getCreationDate(),
                task.getDueDate(),
                task.getUser().getId()
        );
    }
}
