package com.olugbayike.taskManager.task;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("v1/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("")
    public ResponseEntity<Page<TaskResponseDto>> getTasks(
            @RequestParam(name="page", defaultValue = "0") int pageNumber,
            @RequestParam(name="size", defaultValue = "10") int pageSize
    ) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<TaskResponseDto> tasks = taskService.findAllTasks(pageable)
                .map(TaskResponseDto::fromEntity);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDto> getTaskById(@PathVariable("id") Long id) {
        Task task = taskService.findTaskById(id).orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + id));
        return ResponseEntity.ok(TaskResponseDto.fromEntity(task));
    }

    @PostMapping("")
    public ResponseEntity<TaskResponseDto> addTask(@Valid @RequestBody TaskCreateDto task) {
        Task savedTask = taskService.save(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(TaskResponseDto.fromEntity(savedTask));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TaskResponseDto> editTask(@PathVariable Long id, @Valid @RequestBody TaskUpdateDto task) {
        Task updatedTask = taskService.update(id, task);
        return ResponseEntity.ok(TaskResponseDto.fromEntity(updatedTask));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTasks(id);
        return ResponseEntity.noContent().build();
    }
}
