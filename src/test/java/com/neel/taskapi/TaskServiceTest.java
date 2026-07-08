package com.neel.taskapi;

import com.neel.taskapi.exception.TaskNotFoundException;
import com.neel.taskapi.model.Task;
import com.neel.taskapi.repository.TaskRepository;
import com.neel.taskapi.service.TaskService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task task;

    @BeforeEach
    void setUp() {
        task = new Task("Test Task");
        task.setId(1L);
    }

    // ✅ Test 1 — getAllTasks returns list
    @Test
    void getAllTasks_shouldReturnAllTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(task));

        List<Task> result = taskService.getAllTasks();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Test Task");
        verify(taskRepository, times(1)).findAll();
    }

    // ✅ Test 2 — createTask saves and returns task
    @Test
    void createTask_shouldSaveAndReturnTask() {
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task result = taskService.createTask("Test Task");

        assertThat(result.getTitle()).isEqualTo("Test Task");
        assertThat(result.getStatus()).isEqualTo("PENDING");
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    // ✅ Test 3 — updateStatus updates correctly
    @Test
    void updateStatus_shouldUpdateTaskStatus() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task result = taskService.updateStatus(1L, "IN_PROGRESS");

        assertThat(result.getStatus()).isEqualTo("IN_PROGRESS");
        verify(taskRepository, times(1)).save(task);
    }

    // ✅ Test 4 — updateStatus throws when task not found
    @Test
    void updateStatus_shouldThrowWhenTaskNotFound() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateStatus(999L, "DONE"))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessageContaining("999");
    }

    // ✅ Test 5 — deleteTask calls repository
    @Test
    void deleteTask_shouldDeleteTask() {
        when(taskRepository.existsById(1L)).thenReturn(true);

        taskService.deleteTask(1L);

        verify(taskRepository, times(1)).deleteById(1L);
    }

    // ✅ Test 6 — deleteTask throws when not found
    @Test
    void deleteTask_shouldThrowWhenTaskNotFound() {
        when(taskRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask(999L))
            .isInstanceOf(TaskNotFoundException.class);
    }
}