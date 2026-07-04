package com.neel.taskapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.neel.taskapi.model.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {}
