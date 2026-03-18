package com.example.taskmanagement.dto;

import java.util.List;

public class ProjectDetails {
    private Long id;
    private String name;
    private String description;
    private String leader;
    private List<MemberDTO> members;
    private List<TaskDTO> tasks;

    // constructor
    public ProjectDetails(Long id, String name, String description, String leader, List<MemberDTO> members, List<TaskDTO> tasks) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.leader = leader;
        this.members = members;
        this.tasks = tasks;
    }

    // getters/setters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getLeader() { return leader; }
    public List<MemberDTO> getMembers() { return members; }
    public List<TaskDTO> getTasks() { return tasks; }
}
