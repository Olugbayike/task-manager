package com.olugbayike.taskManager.task;


import com.olugbayike.taskManager.user.auth.CustomUserDetails;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "title",
            "priority",
            "status",
            "creationDate",
            "dueDate"
    );

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Optional<Task> findTaskById(Long id) {

        CustomUserDetails user = getCurrentUser();
        Long userId = user.getUserID();

        return taskRepository.findByIdAndUserId(id, userId);
    }

    public Task save(TaskCreateDto toSave) {
        CustomUserDetails currentUser = getCurrentUser();
        Task task = Task.builder()
                .title(toSave.getTitle())
                .description(toSave.getDescription())
                .status(toSave.getStatus())
                .priority(toSave.getPriority())
                .dueDate(toSave.getDueDate())
                .user(currentUser.user())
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

    public Page<Task> filterTasks(
        TaskStatus status,
        TaskPriority priority,
        int page,
        int size
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "creationDate")
        );

        CustomUserDetails user = getCurrentUser();
        Long userId = user.getUserID();

        if (status == null && priority == null){
            return taskRepository.findAllByUserId(pageable, userId);
        }
        if (status != null && priority != null) {
            return taskRepository.findByStatusAndPriorityAndUserId(status, priority, pageable, userId);
        }
        if (status == null) {
            return taskRepository.findByPriorityAndUserId(priority, pageable, userId);
        }

        return taskRepository.findByStatusAndUserId(status, pageable, userId);
    }

    public Page<Task> sortTasks(
            String sortBy,
            Sort.Direction direction,
            int page,
            int size
    ) {

        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort property: " + sortBy);
        }

        if (direction == null) {
            throw new IllegalArgumentException("Sort direction cannot be null");
        }

        Sort sort = Sort.by(direction, sortBy);

        Pageable pageable = PageRequest.of(page, size, sort);

        CustomUserDetails user = getCurrentUser();
        Long userId = user.getUserID();

        return taskRepository.findAllByUserId(pageable, userId);
    }

    public Page<Task> filterAndSortTasks(
            TaskStatus status,
            TaskPriority priority,
            String sortBy,
            Sort.Direction direction,
            int page,
            int size
    ) {

        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort property: " + sortBy);
        }

        if (direction == null) {
            throw new IllegalArgumentException("Sort direction cannot be null");
        }

        Sort sort = Sort.by(direction, sortBy);

        Pageable pageable = PageRequest.of(page, size, sort);

        CustomUserDetails user = getCurrentUser();
        Long userId = user.getUserID();


        if (status == null && priority == null){
            return taskRepository.findAllByUserId(pageable, userId);
        }
        if (status != null && priority != null) {
            return taskRepository.findByStatusAndPriorityAndUserId(status, priority,pageable, userId);
        }
        if (status == null) {
            return taskRepository.findByPriorityAndUserId(priority, pageable, userId);
        }

        return taskRepository.findByStatusAndUserId(status, pageable, userId);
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

    private CustomUserDetails getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assert authentication != null;
        return (CustomUserDetails) authentication.getPrincipal();
    }
}
