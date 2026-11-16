package com.olugbayike.taskManager.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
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
    @NotBlank
    @Size(max=150)
    private String title;

    private String description;

    private TaskStatus status;

    private TaskPriority priority;

//    private LocalDateTime creationDate;

    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueDate;

    public TaskUpdateDto(String title, String description, TaskStatus status, TaskPriority priority, LocalDateTime dueDate) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
//        this.creationDate = creationDate;
        this.dueDate = dueDate;
    }
}
