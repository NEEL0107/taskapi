package com.neel.taskapi.dto;

import jakarta.validation.constraints.*;

public class CreateTaskRequest {

  @NotBlank(message = "Title is required")
  @Size(min = 2, max = 100, message = "Title must be 2-100 characters")
  private String title;

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }
}
