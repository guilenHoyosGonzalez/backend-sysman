package com.example.sysman.service;

import com.example.sysman.model.Task;
import com.example.sysman.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService implements ITaskService{

    private TaskRepository taskRepository;

    // Puedes inyectar el DAO con constructor o setter
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public List<Task> getAllTasks() {
        return taskRepository.getAllTasks();
    }

    @Override
    public Task getTaskById(int id) {
        return taskRepository.getTaskById(id);
    }

    @Override
    public int createTask(String title, String description, Integer completed) {
        return taskRepository.createTask(title, description, completed);
    }

    @Override
    public void updateTask(Task task) {
        taskRepository.updateTask(task);
    }

    @Override
    public void deleteTask(int id) {
        taskRepository.deleteTask(id);
    }

}
