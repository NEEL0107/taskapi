package com.neel.taskapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neel.taskapi.dto.CreateTaskRequest;
import com.neel.taskapi.repository.TaskRepository;
import com.neel.taskapi.repository.UserRepository;

import java.util.Map;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private TaskRepository taskRepository;

  @Autowired
  private UserRepository userRepository;

  private final ObjectMapper objectMapper = new ObjectMapper();

  private String token;

  @BeforeEach
  void setUp() throws Exception {
    taskRepository.deleteAll();

    // Register user if not exists
    if (userRepository.findByUsername("testuser").isEmpty()) {
      mockMvc.perform(
        post("/auth/register")
          .contentType(MediaType.APPLICATION_JSON)
          .content("{\"username\":\"testuser\",\"password\":\"password123\"}")
      );
    }

    // Login and get token
    String loginResponse = mockMvc
      .perform(
        post("/auth/login")
          .contentType(MediaType.APPLICATION_JSON)
          .content("{\"username\":\"testuser\",\"password\":\"password123\"}")
      )
      .andReturn()
      .getResponse()
      .getContentAsString();

    token = objectMapper.readTree(loginResponse).get("token").asText();
  }

  @Test
  void getAllTasks_shouldReturn200() throws Exception {
    mockMvc
      .perform(get("/api/tasks").header("Authorization", "Bearer " + token))
      .andExpect(status().isOk());
  }

  @Test
  void createTask_shouldReturn200() throws Exception {
    CreateTaskRequest request = new CreateTaskRequest();
    request.setTitle("Test Task");

    mockMvc
      .perform(
        post("/api/tasks")
          .header("Authorization", "Bearer " + token)
          .contentType(MediaType.APPLICATION_JSON)
          .content(objectMapper.writeValueAsString(request))
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.title").value("Test Task"))
      .andExpect(jsonPath("$.status").value("PENDING"));
  }

  @Test
  void createTask_withEmptyTitle_shouldReturn400() throws Exception {
    CreateTaskRequest request = new CreateTaskRequest();
    request.setTitle("");

    mockMvc
      .perform(
        post("/api/tasks")
          .header("Authorization", "Bearer " + token)
          .contentType(MediaType.APPLICATION_JSON)
          .content(objectMapper.writeValueAsString(request))
      )
      .andExpect(status().isBadRequest());
  }

  @Test
  void updateStatus_withInvalidId_shouldReturn404() throws Exception {
    mockMvc
      .perform(
        patch("/api/tasks/999/status")
          .header("Authorization", "Bearer " + token)
          .contentType(MediaType.APPLICATION_JSON)
          .content("\"DONE\"")
      )
      .andExpect(status().isNotFound())
      .andExpect(jsonPath("$.message").value("Task not found: 999"));
  }

  @Test
  void deleteTask_shouldReturn200() throws Exception {
    CreateTaskRequest request = new CreateTaskRequest();
    request.setTitle("Delete Me");

    String response = mockMvc
      .perform(
        post("/api/tasks")
          .header("Authorization", "Bearer " + token)
          .contentType(MediaType.APPLICATION_JSON)
          .content(objectMapper.writeValueAsString(request))
      )
      .andReturn()
      .getResponse()
      .getContentAsString();

    Long id = objectMapper.readTree(response).get("id").asLong();

    mockMvc
      .perform(
        delete("/api/tasks/" + id).header("Authorization", "Bearer " + token)
      )
      .andExpect(status().isOk());
  }

  @Test
  void getAllTasks_withoutAuth_shouldReturn401() throws Exception {
    mockMvc.perform(get("/api/tasks")).andExpect(status().isForbidden());
  }
}
