package com.olugbayike.taskManager;


import com.olugbayike.taskManager.task.Task;
import com.olugbayike.taskManager.task.TaskPriority;
import com.olugbayike.taskManager.task.TaskRepository;
import com.olugbayike.taskManager.task.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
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

        Task task = new Task(
                "Integration Test",
                "Testing PostgreSQL",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                LocalDateTime.parse("2026-12-10T15:41:00")
        );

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
}
