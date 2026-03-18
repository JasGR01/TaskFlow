package com.example.taskmanagement.service;



import com.example.taskmanagement.model.*;
import com.example.taskmanagement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepo;
    private final ProjectRepository projectRepo;
    private final UserRepository userRepo;

    public TaskService(TaskRepository taskRepo, ProjectRepository projectRepo, UserRepository userRepo) {
        this.taskRepo = taskRepo;
        this.projectRepo = projectRepo;
        this.userRepo = userRepo;
    }

    @Transactional
    public Task createTask(Long projectId, String title, String description, String deadlineIso, Long assignedUserId) {
        Project project = projectRepo.findById(projectId).orElseThrow();
        Task t = new Task();
        t.setTitle(title);
        t.setDescription(description);
        if (deadlineIso != null) {
            try {
                t.setDeadline(LocalDateTime.parse(deadlineIso));
            } catch (DateTimeParseException e) {
                // ignore or throw
            }
        }
        if (assignedUserId != null) {
            userRepo.findById(assignedUserId).ifPresent(t::setAssignedUser);
        }
        t.setProject(project);
        return taskRepo.save(t);
    }

    public List<Task> listTasksForProject(Long projectId) {
        return taskRepo.findByProjectId(projectId);
    }

    @Transactional
    public Task updateStatus(Long taskId, TaskStatus status, String username) {
        Task t = taskRepo.findById(taskId).orElseThrow();
        if (t.getAssignedUser() == null || !t.getAssignedUser().getUsername().equals(username)) {
            throw new SecurityException("only assigned user can change status");
        }
        t.setStatus(status);
        return taskRepo.save(t);
    }
}

