package com.example.taskmanagement.dto;

import java.util.List;

public class ProjectDTO {
    private Long id;
    private String name;
    private String description;
    private String leaderUsername;
    private List<String> memberUsernames;

    public ProjectDTO(Long id, String name, String description, String leaderUsername, List<String> memberUsernames) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.leaderUsername = leaderUsername;
        this.memberUsernames = memberUsernames;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLeaderUsername() { return leaderUsername; }
    public void setLeaderUsername(String leaderUsername) { this.leaderUsername = leaderUsername; }
    public List<String> getMemberUsernames() { return memberUsernames; }
    public void setMemberUsernames(List<String> memberUsernames) { this.memberUsernames = memberUsernames; }
}

