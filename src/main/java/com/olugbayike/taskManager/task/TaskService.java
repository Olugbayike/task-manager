package com.olugbayike.taskManager.task;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {
    public final TaskRepository taskRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task findTaskById(Long id) {
        return taskRepository.findTaskById(id);
    }

    public Task save(Task toSave) {
        return taskRepository.save(toSave);
    }

    public Page<Task> findAllTasks(Pageable pageable) {
        return taskRepository.findAll(pageable);
    }

    public void deleteTasks(Long id) {
        taskRepository.deleteById(id);
    }

    public Task update(Long id, TaskUpdateDto task) {
        Task existing = findTaskById(id);
        existing.setDescription(task.getDescription());
        existing.setTitle(task.getTitle());
        existing.setCreationDate(task.getCreationDate());
        existing.setPriority(task.getPriority());
        existing.setStatus(task.getStatus());
        existing.setDueDate(task.getDueDate());

        return taskRepository.save(existing);
    }
}
