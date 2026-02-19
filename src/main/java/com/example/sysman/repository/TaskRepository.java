package com.example.sysman.repository;
import com.example.sysman.model.Task;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import java.util.Map;

@Repository
public class TaskRepository {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcCall getAllTasksCall;
    private final SimpleJdbcCall getTaskByIdCall;
    private final SimpleJdbcCall createTaskCall;
    private final SimpleJdbcCall updateTaskCall;
    private final SimpleJdbcCall deleteTaskCall;

    public TaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;

        this.getAllTasksCall = new SimpleJdbcCall(jdbcTemplate)
                .withCatalogName("TASK_PKG")
                .withProcedureName("GET_ALL_TASKS")
                .returningResultSet("p_cursor", (rs, rowNum) -> mapTask(rs));

        this.getTaskByIdCall = new SimpleJdbcCall(jdbcTemplate)
                .withCatalogName("TASK_PKG")
                .withProcedureName("GET_TASK_BY_ID")
                .returningResultSet("p_cursor", (rs, rowNum) -> mapTask(rs));

        this.createTaskCall = new SimpleJdbcCall(jdbcTemplate)
                .withCatalogName("TASK_PKG")
                .withProcedureName("CREATE_TASK");


        this.updateTaskCall = new SimpleJdbcCall(jdbcTemplate)
                .withCatalogName("TASK_PKG")
                .withProcedureName("UPDATE_TASK");

        this.deleteTaskCall = new SimpleJdbcCall(jdbcTemplate)
                .withCatalogName("TASK_PKG")
                .withProcedureName("DELETE_TASK");
    }

    // Obtener todas las tareas
    public List<Task> getAllTasks() {
        Map<String, Object> result = getAllTasksCall.execute();
        return (List<Task>) result.get("p_cursor");
    }

    // Obtener una tarea por ID
    public Task getTaskById(int id) {
        Map<String, Object> result = getTaskByIdCall.execute(Map.of("p_task_id", id));
        List<Task> tasks = (List<Task>) result.get("p_cursor");
        return tasks.isEmpty() ? null : tasks.get(0);
    }

    // Crear una nueva tarea
    public int createTask(String title, String description, Integer completed) {
        Map<String, Object> result = createTaskCall.execute(Map.of(
                "p_title", title,
                "p_description", description,
                "p_completed", completed
        ));
        // Oracle retorna BigDecimal, lo convertimos a int
        return 1;
    }

    // Actualizar una tarea
    public void updateTask(Task task) {
        updateTaskCall.execute(Map.of(
                "p_task_id", task.getTaskId(),
                "p_title", task.getTitle(),
                "p_description", task.getDescription(),
                "p_completed", task.getCompleted()
        ));
    }

    // Eliminar una tarea
    public void deleteTask(int id) {
        deleteTaskCall.execute(Map.of("p_task_id", id));
    }

    // Metodo auxiliar para mapear ResultSet -> Task
    private Task mapTask(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setTaskId(rs.getInt("TASK_ID"));
        task.setTitle(rs.getString("TITLE"));
        task.setDescription(rs.getString("DESCRIPTION"));
        task.setCompleted(rs.getInt("COMPLETED"));
        task.setCreatedAt(rs.getTimestamp("CREATED_AT"));
        task.setUpdatedAt(rs.getTimestamp("UPDATED_AT"));
        return task;
    }
}
