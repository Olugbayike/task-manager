package com.olugbayike.taskManager.task;

import com.olugbayike.taskManager.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("v1/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

//    @GetMapping("")
//    public ResponseEntity<Page<TaskResponseDto>> getTasks(
//            @RequestParam(name="page", defaultValue = "0") int pageNumber,
//            @RequestParam(name="size", defaultValue = "10") int pageSize
//    ) {
//        Pageable pageable = PageRequest.of(pageNumber, pageSize);
//        Page<TaskResponseDto> tasks = taskService.findAllTasks(pageable)
//                .map(TaskResponseDto::fromEntity);
//        return ResponseEntity.ok(tasks);
//    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get task by ID",
            description = "Retrieves a task using its unique ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Task retrieved successfully",
                        content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = TaskResponseDto.class))),
                    @ApiResponse(responseCode = "400", description = "Task not found",
                        content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ApiErrorResponse.class)))
            }
    )
    public ResponseEntity<TaskResponseDto> getTaskById(
            @Parameter(description = "The unique ID of the task") @PathVariable("id") Long id) {
        Task task = taskService.findTaskById(id).orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + id));
        return ResponseEntity.ok(TaskResponseDto.fromEntity(task));
    }

    @GetMapping("")
    public ResponseEntity<Page<TaskResponseDto>> getTasks(
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "priority", required = false) String priority,
            @RequestParam(name = "sortBy", defaultValue = "dueDate") String sortBy,
            @RequestParam(value = "direction", defaultValue = "desc") String direction,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Sort.Direction sortDirection = Sort.Direction.fromOptionalString(direction)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid sort direction " + direction + " expected ASC or DESC"
                ));

        TaskStatus taskStatus = parseEnum(status, TaskStatus.class, "status");
        TaskPriority taskPriority = parseEnum(priority, TaskPriority.class, "priority");
        Page<Task> tasks = taskService.filterAndSortTasks(taskStatus, taskPriority, sortBy, sortDirection, page, size);
        Page<TaskResponseDto> responseTasks = tasks.map(TaskResponseDto::fromEntity);
        return ResponseEntity.ok(responseTasks);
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

    private <E extends Enum<E>> E parseEnum(String value, Class<E> enumClass, String paramName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Arrays.stream(enumClass.getEnumConstants())
                .filter(constant -> constant.name().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid " + paramName + " '" + value + "'. Allowed values: " + Arrays.toString(enumClass.getEnumConstants())));
    }
}
