package com.olugbayike.taskManager.task;


import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Optional<Task> findTaskById(Long id) {
        return taskRepository.findById(id);
    }

    public Task save(TaskCreateDto toSave) {
        Task task = Task.builder()
                .title(toSave.getTitle())
                .description(toSave.getDescription())
                .status(toSave.getStatus())
                .priority(toSave.getPriority())
                .dueDate(toSave.getDueDate())
                .build();
        return taskRepository.save(task);
    }

    public Page<Task> findAllTasks(Pageable pageable) {
        return taskRepository.findAll(pageable);
    }

    public void deleteTasks(Long id) {
        Task existing = findTaskById(id).orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + id));
        taskRepository.delete(existing);
    }

    @Transactional
    public Task update(Long id, TaskUpdateDto task) {
        Task existing = findTaskById(id).orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + id));
        if(StringUtils.hasText(task.getDescription())) {
            existing.setDescription(task.getDescription());
        }
        if (task.getTitle() != null) {
            existing.setTitle(task.getTitle());
        }
        if (task.getPriority() != null) {
            existing.setPriority(task.getPriority());
        }
        if (task.getStatus() != null) {
            existing.setStatus(task.getStatus());
        }
        if (task.getDueDate() != null) {
            existing.setDueDate(task.getDueDate());
        }

        return taskRepository.save(existing);
    }
}
