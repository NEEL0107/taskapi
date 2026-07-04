package com.neel.taskapi.controller;

import com.neel.taskapi.dto.CreateTaskRequest;
import com.neel.taskapi.model.Task;
import com.neel.taskapi.service.TaskService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

  private final TaskService taskService;

  public TaskController(TaskService taskService) {
    this.taskService = taskService;
  }

  @GetMapping
  public List<Task> getAllTasks() {
    return taskService.getAllTasks();
  }

  @PostMapping
  public Task createTask(@Valid @RequestBody CreateTaskRequest request) {
    return taskService.createTask(request.getTitle());
  }

  @PatchMapping("/{id}/status")
  public Task updateStatus(@PathVariable Long id, @RequestBody String status) {
    return taskService.updateStatus(id, status);
  }

  @DeleteMapping("/{id}")
  public String deleteTask(@PathVariable Long id) {
    taskService.deleteTask(id);
    return "Task deleted";
  }
}
