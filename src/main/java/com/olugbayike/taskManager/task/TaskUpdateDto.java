package com.olugbayike.taskManager.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class TaskUpdateDto {
    @NotBlank(message = "Title can't be empty")
    @Size(max=150, message = "Title is more than 150 characters")
    private String title;

    private String description;

    private TaskStatus status;

    private TaskPriority priority;

//    private LocalDateTime creationDate;

    @Future(message = "Due date must be in the future")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueDate;

    public TaskUpdateDto(String title, @Nullable String description, @Nullable TaskStatus status, @Nullable TaskPriority priority, @Nullable LocalDateTime dueDate) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
//        this.creationDate = creationDate;
        this.dueDate = dueDate;
    }

}
