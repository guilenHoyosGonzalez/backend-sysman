package com.example.sysman.controller;

import com.example.sysman.exception.RecursoNoEncontradoException;
import com.example.sysman.model.DTOTask;
import com.example.sysman.model.Task;
import com.example.sysman.service.TaskService;
import com.fasterxml.jackson.annotation.JsonView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api")
@CrossOrigin(origins = "http://localhost:4200")
public class TaskController {

    private static final Logger logger=
            LoggerFactory.getLogger(TaskController.class);

    @Autowired
    TaskService taskService;

    @GetMapping("/tasks")
    public ResponseEntity<Map<String, Object>> listarTodas() {
        Map<String, Object> response = new HashMap<>();

        List<Task> tareas = taskService.getAllTasks();
        List<Map<String, Object>> tareasFormateadas = new ArrayList<>();

        for (Task task : tareas) {
            Map<String, Object> taskMap = new HashMap<>();
            taskMap.put("id", task.getTaskId());
            taskMap.put("title", task.getTitle());
            taskMap.put("description", task.getDescription());
            taskMap.put("completed", task.getCompleted());
            tareasFormateadas.add(taskMap);
        }

        response.put("success", true);
        response.put("count", tareas.size());
        response.put("data", tareasFormateadas); // Usar la lista formateada
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/tasks")
    public ResponseEntity<Map<String, Object>> createTask(
            @RequestBody Task taskBody) {
        Map<String, Object> response = new HashMap<>();

        if (taskBody.getTitle() == null || taskBody.getTitle().trim().isEmpty()) {
            response.put("error", "El título es obligatorio");
            response.put("status", HttpStatus.BAD_REQUEST.value());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (taskBody.getCompleted() == null) {
            response.put("error", "El campo completed es obligatorio");
            response.put("status", HttpStatus.BAD_REQUEST.value());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (taskBody.getDescription() == null || taskBody.getDescription().trim().isEmpty()) {
            response.put("error", "El campo descripcion es obligatorio");
            response.put("status", HttpStatus.BAD_REQUEST.value());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        try {

            Task newTask = new Task();
            newTask.setTitle(taskBody.getTitle());
            newTask.setDescription(taskBody.getDescription());
            newTask.setCompleted(taskBody.getCompleted());

            taskService.createTask(newTask.getTitle(),
                    newTask.getDescription(),
                    newTask.getCompleted());

            response.put("success", true);
            response.put("message", "Tarea registrada exitosamente");
            response.put("data", newTask);
            response.put("status", HttpStatus.CREATED.value());
            response.put("timestamp", LocalDateTime.now());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            response.put("error", "Error al registrar la tarea");
            response.put("message", e.getMessage());
            response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<Map<String, Object>> getTaskById(
            @PathVariable int id) {

        Map<String, Object> response = new HashMap<>();
        Task task = this.taskService.getTaskById(id);

        if (task == null) {
            response.put("error", "No se encontró la tarea con ID: " + id);
            response.put("status", HttpStatus.NOT_FOUND.value());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        response.put("success", true);
        response.put("data", task);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<Map<String, String>> updateTask(
            @PathVariable int id,
            @RequestBody Task taskBody) {

        Map<String, String> answer = new HashMap<>();
        Task task = this.taskService.getTaskById(id);

        if (task != null) {
            if (taskBody.getTitle() == null || taskBody.getTitle().trim().isEmpty()) {
                answer.put("error", "El título no puede estar vacío");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(answer);
            }

            if (taskBody.getDescription() == null || taskBody.getDescription().trim().isEmpty()) {
                answer.put("error", "La descripción no puede estar vacía");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(answer);
            }

            task.setDescription(taskBody.getDescription());
            task.setTitle(taskBody.getTitle());
            task.setCompleted(taskBody.getCompleted());
            this.taskService.updateTask(task);

            answer.put("success", "Task actualizada correctamente");
            answer.put("description", task.getDescription());
            answer.put("title", task.getTitle());

            return ResponseEntity.status(HttpStatus.OK).body(answer);

        } else {
            answer.put("error", "No se encontró la tarea con ID: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(answer);
        }
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Map<String, String>> deleteTask(@PathVariable int id) {
        Map<String, String> answer = new HashMap<>();

        Task task = this.taskService.getTaskById(id);
        if (task == null) {
            answer.put("error", "No se encontró la tarea con ID: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(answer);
        }
        this.taskService.deleteTask(id);
        answer.put("success", "Tarea eliminada correctamente");
        answer.put("id", String.valueOf(id));

        return ResponseEntity.ok(answer);
    }
}
