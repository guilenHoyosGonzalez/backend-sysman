package com.example.sysman.service;

import com.example.sysman.model.Task;

import java.util.List;

public interface ITaskService {
    List<Task> getAllTasks();
    Task getTaskById(int id);
    int createTask(String title, String description, Integer completed);
    void updateTask(Task task);
    void deleteTask(int id);

}
