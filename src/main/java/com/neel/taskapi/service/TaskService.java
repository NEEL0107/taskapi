package com.neel.taskapi.service;

import com.neel.taskapi.exception.TaskNotFoundException;
import com.neel.taskapi.model.Task;
import com.neel.taskapi.repository.TaskRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

  private final TaskRepository taskRepository;

  public TaskService(TaskRepository taskRepository) {
    this.taskRepository = taskRepository;
  }

  public List<Task> getAllTasks() {
    return taskRepository.findAll();
  }

  public Task createTask(String title) {
    Task task = new Task(title);
    return taskRepository.save(task);
  }

  public Task updateStatus(Long id, String status) {
    Task task = taskRepository
      .findById(id)
      .orElseThrow(() -> new TaskNotFoundException(id));
    task.setStatus(status);
    return taskRepository.save(task);
  }

  public void deleteTask(Long id) {
    if (!taskRepository.existsById(id)) {
      throw new TaskNotFoundException(id);
    }
    taskRepository.deleteById(id);
  }
}
