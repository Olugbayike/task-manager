package com.olugbayike.taskManager;


import com.olugbayike.taskManager.task.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class TaskIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("task_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskService taskService;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    Task task;
    Task task2;
    Task taskCompleted;
    Task taskCompleted2;
    Task taskInProgress;
    Task taskInProgress2;
    List<Task> tasks = new ArrayList<>();

    private final List<LocalDateTime> EXPECTED_DATE = List.of(
            LocalDateTime.parse("2026-12-08T15:41:00"),
            LocalDateTime.parse("2026-12-09T15:41:00"),
            LocalDateTime.parse("2026-12-10T15:41:00"),
            LocalDateTime.parse("2026-12-11T15:41:00"),
            LocalDateTime.parse("2026-12-12T15:41:00"),
            LocalDateTime.parse("2026-12-15T15:41:00")
    );

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();

        task = new Task(
                "Integration Test Todo 1",
                "Testing PostgreSQL",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                LocalDateTime.parse("2026-12-10T15:41:00")
        );

        task2 = new Task(
                "Integration Test Todo 2",
                "Testing PostgreSQL",
                TaskStatus.TODO,
                TaskPriority.LOW,
                LocalDateTime.parse("2026-12-12T15:41:00")
        );

        taskCompleted = new Task(
                "Integration Test Completed 1",
                "Testing PostgreSQL",
                TaskStatus.COMPLETED,
                TaskPriority.HIGH,
                LocalDateTime.parse("2026-12-08T15:41:00")
        );

        taskCompleted2 = new Task(
                "Integration Test Completed 2",
                "Testing PostgreSQL",
                TaskStatus.COMPLETED,
                TaskPriority.MEDIUM,
                LocalDateTime.parse("2026-12-11T15:41:00")
        );

        taskInProgress = new Task(
                "Integration Test in Progress 1",
                "Testing PostgreSQL",
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                LocalDateTime.parse("2026-12-15T15:41:00")
        );

        taskInProgress2 = new Task(
                "Integration Test in Progress 2",
                "Testing PostgreSQL",
                TaskStatus.IN_PROGRESS,
                TaskPriority.LOW,
                LocalDateTime.parse("2026-12-09T15:41:00")
        );

        tasks.add(task);
        tasks.add(task2);
        tasks.add(taskInProgress);
        tasks.add(taskInProgress2);
        tasks.add(taskCompleted);
        tasks.add(taskCompleted2);

    }

    @Test
    void createTask_WhenValidRequest_PersistTask() throws Exception {
        mockMvc.perform(post("/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "title": "Integration Test",
                            "description": "Testing PostgreSQL",
                            "status": "TODO",
                            "priority": "HIGH",
                            "dueDate": "2026-12-10 15:41:00"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Integration Test"))
                .andExpect(jsonPath("$.id").isNumber());

        //retrieve the task from the database
        List<Task> tasks = taskRepository.findAll();
        assertEquals(1, taskRepository.count());

        Optional<Task> savedTask = taskRepository.findAll()
                        .stream()
                        .filter(task -> task.getTitle().equals("Integration Test"))
                        .findFirst();

        assertTrue(savedTask.isPresent());
        assertEquals(TaskPriority.HIGH, tasks.getFirst().getPriority());
    }

    @Test
    void getTaskById_WhenTaskExists_ReturnsTask() throws Exception {
        // create and save a task in the database.
//        mockMvc.perform(post("v1/tasks")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content("""
//                       {
//                            "title": "Integration Test",
//                            "description": "Testing PostgreSQL",
//                            "status": "TODO",
//                            "priority": "HIGH",
//                            "dueDate": "2026-12-10 15:41:00"
//                       }
//                       """))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.title").value("Integration Test"))
//                .andExpect(jsonPath("$.status").value("TODO"));

        Task savedTask = taskRepository.save(task);
        // retrieve its generic Id
        Long id = savedTask.getId();

        // send a get request using MockMvc
        mockMvc.perform(get("/v1/tasks/"+ id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Integration Test"))
                .andExpect(jsonPath("$.status").value("TODO"));

        // Assert the response

    }

    @Test
    void update_WhenTaskExists_UpdatesTask() throws Exception {
        // Save existing task


        Task savedTask = taskRepository.save(task);
        Long id = savedTask.getId();

        // send patch request using generated id
        mockMvc.perform(patch("/v1/tasks/"+ id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Unit Test",
                                    "description": "Testing get",
                                    "status": "COMPLETED",
                                    "priority": "MEDIUM",
                                    "dueDate": "2026-12-21 15:41:00"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Unit Test"))
                .andExpect(jsonPath("$.description").value("Testing get"))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"))
                .andExpect(jsonPath("$.dueDate").value("2026-12-21 15:41:00"));

        // retrieving the task from PostgreSQL
        Optional<Task> retrievedTask = taskRepository.findById(id);
        if (retrievedTask.isPresent()) {
            assertEquals("Unit Test", retrievedTask.get().getTitle());
            assertEquals("Testing get", retrievedTask.get().getDescription());
            assertEquals(TaskStatus.COMPLETED, retrievedTask.get().getStatus());
            assertEquals(TaskPriority.MEDIUM, retrievedTask.get().getPriority());
            assertEquals(LocalDateTime.parse("2026-12-21T15:41:00"), retrievedTask.get().getDueDate());
        }
    }

    @Test
    void updateTask_WhenValidRequest_UpdatesTask() throws Exception {
        Task savedTask = taskRepository.save(task);
        long id = savedTask.getId();
        mockMvc.perform(patch("/v1/tasks/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "title": "Updated Integration Task",
                            "priority": "LOW"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Integration Task"))
                .andExpect(jsonPath("$.priority").value("LOW"));

        Task persistedTask = taskRepository.findById(id).orElseThrow();

        assertEquals("Updated Integration Task", persistedTask.getTitle());
        assertEquals(TaskPriority.LOW, persistedTask.getPriority());

    }

    @Test
    void updateTask_WhenNonExistentId_ReturnNotFound() throws Exception{
        long initialCount = taskRepository.count();
        mockMvc.perform(patch("/v1/tasks/22")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "title": "Updated Integration Task",
                            "priority": "LOW"
                        }
                        """))
                .andExpect(status().isNotFound());

        assertEquals(initialCount, taskRepository.count());
    }

    @Test
    void updateTask_WhenBadRequest_ReturnsBadRequest() throws Exception {
        Task savedTask = taskRepository.save(task);
        long id = savedTask.getId();
        mockMvc.perform(patch("/v1/tasks/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "title": "",
                            "priority": "LOW"
                        }
                        """))
                .andExpect(status().isBadRequest());

        Task persistedTask = taskRepository.findById(id).orElseThrow();
        assertEquals(task.getTitle(), persistedTask.getTitle());
        assertEquals(task.getPriority(), persistedTask.getPriority());
        assertEquals(task.getStatus(), persistedTask.getStatus());
    }

    @Test
    void updateTask_WhenOnlyOneFieldSupplied_UpdatesTask() throws Exception {
        Task savedTask = taskRepository.save(task);
        long id = savedTask.getId();

        mockMvc.perform(patch("/v1/tasks/"+id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                "title" : "Update Task"
                            }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Update Task"));

        Task persistedTask = taskRepository.findById(id).orElseThrow();
        assertEquals("Update Task", persistedTask.getTitle());
        assertEquals(task.getDescription(), persistedTask.getDescription());
        assertEquals(task.getStatus(), persistedTask.getStatus());
        assertEquals(task.getPriority(), persistedTask.getPriority());
        assertEquals(task.getDueDate(), persistedTask.getDueDate());
    }

    @Test
    void updateTasks_WhenValidRequest_UpdatesTasks() throws Exception {
        Task savedTask = taskRepository.save(task);
        long id = savedTask.getId();

        mockMvc.perform(patch("/v1/tasks/"+ id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title" : "Updated Title",
                        "priority" : "LOW"
                    }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.priority").value("LOW"));

        Task persistedTask = taskRepository.findById(id).orElseThrow();

        assertEquals("Updated Title", persistedTask.getTitle());
        assertEquals(TaskPriority.LOW,persistedTask.getPriority());
        assertEquals(task.getStatus(), persistedTask.getStatus());
        assertEquals(task.getDescription(), persistedTask.getDescription());
        assertEquals(task.getId(), persistedTask.getId());
    }

    @Test
    void deleteTask_WhenTaskExists_DeletesTask() throws Exception {
        Task savedTask = taskRepository.save(task);
        Long id = savedTask.getId();

        mockMvc.perform(delete("/v1/tasks/"+id))
                .andExpect(status().isNoContent());

        Optional<Task> deletedTask = taskRepository.findById(id);
        assertFalse(deletedTask.isPresent());
    }

    @Test
    void deleteTask_WhenTaskDoesNotExist_ReturnsNotFound() throws Exception {
        long countBefore = taskRepository.count();

        mockMvc.perform(delete("/v1/tasks/77"))
                .andExpect(status().isNotFound());

        assertEquals(countBefore, taskRepository.count());
    }

    @Test
    void getTask_whenStatusTODO_ReturnTODO() throws Exception {
        taskRepository.saveAll(tasks);

        Page<Task> result = taskService.filterTasks(
                TaskStatus.TODO,
                null,
                0,
                10
        );

        assertEquals(2, result.getTotalElements());

    }

    @Test
    void getTask_WhenPriorityHigh_ReturnHigh() {
        taskRepository.saveAll(tasks);

        Page<Task> result = taskService.filterTasks(
                null,
                TaskPriority.HIGH,
                0,
                10
        );

        List<TaskPriority> filteredResult = result.stream()
                .map(Task::getPriority)
                .toList();

        List<TaskPriority> expectedList = List.of(TaskPriority.HIGH, TaskPriority.HIGH, TaskPriority.HIGH);
        assertEquals(expectedList, filteredResult);
    }

    @Test
    void getTask_WhenPriorityHighAndStatusTodo_ReturnPriorityHighAndStatusTodo() {
        taskRepository.saveAll(tasks);

        Page<Task> result = taskService.filterAndSortTasks(
                TaskStatus.TODO,
                TaskPriority.HIGH,
                "dueDate",
                Sort.Direction.ASC,
                0,
                10
        );

        List<TaskPriority> resultPriority= result.stream()
                .map(Task::getPriority)
                .toList();

        List<TaskStatus> resultStatus= result.stream()
                .map(Task::getStatus)
                .toList();

        List<TaskPriority> expectedPriority = List.of(TaskPriority.HIGH);
        List<TaskStatus> expectedStatus = List.of(TaskStatus.TODO);

        assertEquals(expectedPriority, resultPriority);
        assertEquals(expectedStatus, resultStatus);
    }

    @Test
    void getResult_WhenSortAsc_ReturnSortedAsc() {
        taskRepository.saveAll(tasks);

        Page<Task> result = taskService.sortTasks(
                "dueDate",
                Sort.Direction.ASC,
                0,
                10
        );

        List<LocalDateTime> resultDate = result.stream()
                .map(Task::getDueDate)
                .toList();

        assertEquals(EXPECTED_DATE, resultDate);
    }

    @Test
    void getResult_WhenSortDesc_ReturnSortedDesc() {
        taskRepository.saveAll(tasks);

        Page<Task> result = taskService.sortTasks(
                "dueDate",
                Sort.Direction.DESC,
                0,
                10
        );

        List<LocalDateTime> resultDate = result.stream()
                .map(Task::getDueDate)
                .toList();

        assertEquals(EXPECTED_DATE.reversed(), resultDate);
    }


    @Test
    void getTask_WhenRequestDueDateAsc_ReturnDueDataASC() {
        taskRepository.saveAll(tasks);


        Page<Task> result = taskService.sortTasks(
                "dueDate",
                Sort.Direction.ASC,
                0,
                10);

        List<LocalDateTime> sortedResultDates = result.getContent()
                .stream()
                .map(Task::getDueDate)
                .toList();

        List<LocalDateTime>  sortedTasksDates  = tasks.stream()
                .map(Task::getDueDate)
                .sorted()
                .toList();

        assertEquals(sortedResultDates, sortedTasksDates);

        List<Long> sortedResultIds = result.getContent()
                .stream()
                .map(Task::getId)
                .toList();

        List<Long>  sortedTasksIds  = tasks.stream()
                .sorted(Comparator.comparing(Task::getDueDate))
                .map(Task::getId)
                .toList();

        assertEquals(sortedResultIds, sortedTasksIds);
    }

    @Test
    void getTask_WhenRequestingPageAndSize_ReturnsExactPageAndSize() {
        taskRepository.saveAll(tasks);

        Page<Task> pagedTasks = taskService.filterTasks(TaskStatus.TODO, null,0,2);

        assertEquals(2, pagedTasks.getTotalElements());
        assertEquals(1, pagedTasks.getTotalPages());

        List<TaskStatus> taskStatusList = pagedTasks.getContent().stream().map(Task::getStatus).toList();

        assertEquals(List.of(TaskStatus.TODO,TaskStatus.TODO), taskStatusList);
    }
}
