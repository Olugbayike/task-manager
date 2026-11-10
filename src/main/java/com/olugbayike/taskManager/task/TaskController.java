package com.olugbayike.taskManager.task;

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
    @Autowired
    TaskService taskService;


    @GetMapping("/")
    public ResponseEntity<List<Task>> getTasks(@RequestParam(name="page") int pageNumber, @RequestParam(name="size") int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<Task> tasks = taskService.findAllTasks(pageable);
        List<Task> taskList = tasks.getContent();
        return ResponseEntity.ok(taskList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable("id") Long id) {
        Task task = taskService.findTaskById(id);
        return ResponseEntity.ok(task);
    }

    @PostMapping("/")
    public ResponseEntity<Task> addTask(@RequestBody Task task) {
        Task savedTask = taskService.save(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTask);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> editTask(@PathVariable Long id, @RequestBody TaskUpdateDto task) {
        Task updatedTask = taskService.update(id, task);
        return ResponseEntity.ok(updatedTask);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTasks(id);
        return ResponseEntity.noContent().build();
    }
}
