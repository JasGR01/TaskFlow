package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.ProjectDTO;
import com.example.taskmanagement.dto.ProjectDetails;
import com.example.taskmanagement.dto.TaskRequest;
import com.example.taskmanagement.model.Invitation;
import com.example.taskmanagement.model.InvitationStatus;
import com.example.taskmanagement.model.Project;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.service.ProjectService;
import com.example.taskmanagement.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/projects")
public class ProjectController {
    private final ProjectService projectService;
    private final TaskService taskService;

    public ProjectController(ProjectService projectService, TaskService taskService) {
        this.projectService = projectService;
        this.taskService = taskService;
    }
    @GetMapping
    public ResponseEntity<?> getAllProjects() {
        // Return DTOs instead of raw entities
        List<ProjectDTO> projectsDTO = projectService.getAllProjectsDTO();
        return ResponseEntity.ok(projectsDTO);
    }


    @PostMapping
    public ResponseEntity<?> createProject(@RequestBody Map<String,String> body, Authentication auth) {
        String name = body.get("name");
        String description = body.get("description");
        Project p = projectService.createProject(name, description, auth.getName());
        return ResponseEntity.ok(p);
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<?> joinProject(@PathVariable Long id, Authentication auth) {
        String res = projectService.joinProject(id, auth.getName());
        return ResponseEntity.ok(Map.of("result", res));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProject(@PathVariable Long id) {
        Project project = projectService.getProjectById(id).orElseThrow();

        List<Task> tasks = taskService.listTasksForProject(id);

        ProjectDetails projectDetails = projectService.getProjectDetailsDTO(project, tasks);

        return ResponseEntity.ok(projectDetails);
    }

    @PostMapping("/{id}/invite")
    public ResponseEntity<?> inviteUser(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            Authentication auth) {

        String usernameToInvite = body.get("username");
        String leaderUsername = auth.getName();

        try {
            Invitation invitation = projectService.inviteUser(id, usernameToInvite, leaderUsername);
            return ResponseEntity.ok(invitation);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }
    @GetMapping("/invitations")
    public ResponseEntity<?> getUserInvitations(Authentication auth) {
        String username = auth.getName();
        List<Invitation> invitations = projectService.getInvitationsForUser(username)
                .stream()
                .filter(inv -> inv.getStatus() == InvitationStatus.PENDING)
                .collect(Collectors.toList());
        return ResponseEntity.ok(invitations);
    }
    @PostMapping("/invitations/{invId}/respond")
    public ResponseEntity<?> respondInvitation(
            @PathVariable Long invId,
            @RequestBody Map<String, String> body,
            Authentication auth) {

        String username = auth.getName();
        String response = body.get("response"); // "ACCEPTED" or "DECLINED"

        try {
            Invitation invitation = projectService.respondToInvitation(invId, username, response);
            return ResponseEntity.ok(invitation);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    // Create & assign task (leader only)
    @PostMapping("/{id}/tasks")
    public ResponseEntity<?> createTask(@PathVariable Long id, @RequestBody TaskRequest req, Authentication auth) {
        boolean isLeader = projectService.isLeader(id, auth.getName());
        if (!isLeader) return ResponseEntity.status(403).body(Map.of("error", "only leader can create tasks"));
        Task t = taskService.createTask(id, req.getTitle(), req.getDescription(), req.getDeadline(), req.getAssignedUserId());
        return ResponseEntity.ok(t);
    }
}

