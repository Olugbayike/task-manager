package com.olugbayike.taskManager.task;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class TaskUpdateDto {
    private String title;

    private String description;

    private String status;

    private String priority;

    private LocalDateTime creationDate;

    private LocalDateTime dueDate;

    public TaskUpdateDto(String title, String description, String status, String priority, LocalDateTime creationDate, LocalDateTime dueDate) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.creationDate = creationDate;
        this.dueDate = dueDate;
    }
}
