package com.olugbayike.taskManager.task;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Setter
@Getter
@ToString
@Entity
public class Task {
    @Id
    private Long id;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "status")
    private String status;

    @Column(name = "priority")
    private String priority;

    @Column(name = "creationDate")
    private LocalDateTime creationDate;

    @Column(name = "dueDate")
    private LocalDateTime dueDate;

    public Task(Long id, String title, String description, String status, String priority, LocalDateTime creationDate, LocalDateTime dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.creationDate = creationDate;
        this.dueDate = dueDate;
    }

}
