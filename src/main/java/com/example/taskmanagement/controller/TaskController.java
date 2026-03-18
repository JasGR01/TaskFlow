package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.StatusUpdateRequest;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService taskService;
    public TaskController(TaskService taskService) { this.taskService = taskService; }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest req, Authentication auth) {
        TaskStatus status;
        try {
            status = TaskStatus.valueOf(req.getStatus());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body("invalid status");
        }
        try {
            Task updated = taskService.updateStatus(id, status, auth.getName());
            return ResponseEntity.ok(updated);
        } catch (SecurityException ex) {
            return ResponseEntity.status(403).body(ex.getMessage());
        }
    }
}

