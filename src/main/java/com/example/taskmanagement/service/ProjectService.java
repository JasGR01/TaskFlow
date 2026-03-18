package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.MemberDTO;
import com.example.taskmanagement.dto.ProjectDTO;
import com.example.taskmanagement.dto.ProjectDetails;
import com.example.taskmanagement.dto.TaskDTO;
import com.example.taskmanagement.model.*;
import com.example.taskmanagement.repository.InvitationRepository;
import com.example.taskmanagement.repository.ProjectMemberRepository;
import com.example.taskmanagement.repository.ProjectRepository;
import com.example.taskmanagement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository pmRepo;
    private final InvitationRepository invitationRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository, ProjectMemberRepository pmRepo, InvitationRepository invitationRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.pmRepo = pmRepo;
        this.invitationRepository = invitationRepository;
    }

    // -------------------- Project operations --------------------

    @Transactional
    public Project createProject(String name, String description, String creatorUsername) {
        User leader = userRepository.findByUsername(creatorUsername).orElseThrow();
        Project p = new Project();
        p.setName(name);
        p.setDescription(description);
        p.setLeader(leader);

        Project saved = projectRepository.save(p);

        ProjectMember pm = new ProjectMember();
        pm.setProject(saved);
        pm.setUser(leader);
        pm.setRole("LEADER");
        pmRepo.save(pm);

        return saved;
    }

    @Transactional
    public String joinProject(Long projectId, String username) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        User user = userRepository.findByUsername(username).orElseThrow();

        Optional<ProjectMember> existing = pmRepo.findByProjectAndUser(project, user);
        if (existing.isPresent()) return "already a member";

        ProjectMember pm = new ProjectMember();
        pm.setProject(project);
        pm.setUser(user);
        pm.setRole("MEMBER");
        pmRepo.save(pm);

        return "joined";
    }

    public boolean isLeader(Long projectId, String username) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        return project.getLeader() != null && project.getLeader().getUsername().equals(username);
    }

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
    }

    // -------------------- DTO conversions --------------------

    public List<ProjectDTO> getAllProjectsDTO() {
        return getAllProjects().stream()
                .map(p -> new ProjectDTO(
                        p.getId(),
                        p.getName(),
                        p.getDescription(),
                        p.getLeader().getUsername(),
                        p.getMembers().stream()
                                .map(pm -> pm.getUser().getUsername())
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
    }

    public ProjectDetails getProjectDetailsDTO(Project project, List<Task> tasks) {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        List<TaskDTO> taskDTOs = tasks.stream()
                .map(t -> new TaskDTO(
                        t.getId(),
                        t.getTitle(),
                        t.getDescription(),
                        t.getStatus() != null ? t.getStatus().name() : "PENDING",
                        t.getAssignedUser().getUsername(),
                        t.getDeadline() != null ? t.getDeadline().format(formatter) : null
                ))
                .collect(Collectors.toList());

        List<MemberDTO> memberDTOs = project.getMembers().stream()
                .map(pm -> new MemberDTO(pm.getUser().getId(), pm.getUser().getUsername()))
                .collect(Collectors.toList());
        return new ProjectDetails(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getLeader().getUsername(),
                memberDTOs,
                taskDTOs
        );
    }

    @Transactional
    public Invitation inviteUser(Long projectId, String usernameToInvite, String leaderUsername) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        User leader = userRepository.findByUsername(leaderUsername).orElseThrow();
        if (!project.getLeader().equals(leader))
            throw new RuntimeException("Only leader can invite");

        User invitee = userRepository.findByUsername(usernameToInvite).orElseThrow();

        Invitation invitation = new Invitation();
        invitation.setProject(project);
        invitation.setUser(invitee);
        invitation.setStatus(InvitationStatus.PENDING);

        return invitationRepository.save(invitation);
    }
    public List<Invitation> getInvitationsForUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return invitationRepository.findByUser(user);
    }
    @Transactional
    public Invitation respondToInvitation(Long invitationId, String username, String response) {
        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new RuntimeException("Invitation not found"));

        if (!invitation.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Cannot respond to someone else's invitation");
        }

        if (response.equalsIgnoreCase("ACCEPTED")) {
            invitation.setStatus(InvitationStatus.ACCEPTED);

            // Add user to project members
            ProjectMember pm = new ProjectMember();
            pm.setProject(invitation.getProject());
            pm.setUser(invitation.getUser());
            pm.setRole("MEMBER");
            pmRepo.save(pm);

        } else if (response.equalsIgnoreCase("DECLINED")) {
            invitation.setStatus(InvitationStatus.DECLINED);
        } else {
            throw new RuntimeException("Invalid response. Must be ACCEPTED or DECLINED.");
        }

        return invitationRepository.save(invitation);
    }

}
