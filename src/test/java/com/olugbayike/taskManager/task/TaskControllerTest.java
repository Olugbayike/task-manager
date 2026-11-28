package com.olugbayike.taskManager.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
public class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    private Task mockTask;

    @BeforeEach
    void init() {
        LocalDateTime currentTime = LocalDateTime.now();
        mockTask = new Task(
                1L,
                "Homework 1",
                "Learning JSON",
                TaskStatus.IN_PROGRESS,
                TaskPriority.MEDIUM,
                currentTime,
                LocalDateTime.parse("2026-11-25T15:41:00")
        );

        when(taskService.findTaskById(1L))
                .thenReturn(Optional.of(mockTask));
    }
    @Test
    public void getById_WhenTaskExists_ReturnsTask() throws Exception {
        when(taskService.findTaskById(1L))
                .thenReturn(Optional.of(mockTask));

        mockMvc.perform(get("/v1/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Homework 1"))
                .andExpect(jsonPath("$.description").value("Learning JSON"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"));

        verify(taskService).findTaskById(1L);
    }

    @Test
    public void getById_WhenTaskDoesNotEExist_ReturnTaskNotFound() throws Exception {
        when(taskService.findTaskById(1L))
                .thenReturn(Optional.empty());
        mockMvc.perform(get("/v1/tasks/1"))
                .andExpect(status().isNotFound());
        verify(taskService).findTaskById(1L);
    }

    @Test
    public void createTask_WhenValidRequest_ReturnsCreatedTask() throws Exception {

        Task savedTask = new Task(
                2L,
                "Homework 2",
                "Learning Mockito",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                LocalDateTime.now(),
                LocalDateTime.parse("2026-11-25T15:41:00")
        );

        when(taskService.save(any(TaskCreateDto.class)))
                .thenReturn(savedTask);

        String json = """
                       {
                         "title": "Homework 2",
                         "description": "Learning Mockito",
                         "status": "TODO",
                         "priority": "HIGH",
                         "dueDate": "2026-11-25 15:41:00"
                       }
                       """;
        mockMvc.perform(post("/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.title").value("Homework 2"))
                .andExpect(jsonPath("$.description").value("Learning Mockito"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.dueDate").value("2026-11-25 15:41:00"));

        verify(taskService).save(any(TaskCreateDto.class));
    }

    @Test
    public void createTask_WhenInvalidRequest_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                {
                    "title": "",
                    "description": "Learning Mockito",
                    "status": "TODO",
                    "priority": "HIGH",
                    "dueDate": "2026-12-10 15:41:00"
                }
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"))
                .andExpect(jsonPath("$.errors[0].message").value("Title can't be empty"));
//                .andExpect(result -> assertInstanceOf(HttpClientErrorException.BadRequest.class, result.getResolvedException()))
//                .andExpect(result -> assertEquals("Title can't be empty", result.getResponse().getContentAsString()));
//                .andExpect(result -> assertEquals("Title can't be empty", result.getResponse()));;


        // Verify that task service.save is never called
        verify(taskService, never()).save(any(TaskCreateDto.class));
    }

    @Test
    public void createTask_WhenInvalidRequest_ReturnsTitleExceeds150Chars() throws Exception {
        mockMvc.perform(post("/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                    "title": "Clear writing keeps the reader moving from one idea to the next without unnecessary friction. Every sentence should earn its place by adding concrete detail, sharpening a point, or moving the explanation forward.",
                    "description": "Learning Mockito",
                    "status": "TODO",
                    "priority": "HIGH",
                    "dueDate": "2026-12-10 15:41:00"
                }
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"))
                .andExpect(jsonPath("$.errors[0].message").value("Title is more than 150 characters"));
    }
}
