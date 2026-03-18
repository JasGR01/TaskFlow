package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.ProjectMember;
import com.example.taskmanagement.model.Project;
import com.example.taskmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {
    Optional<ProjectMember> findByProjectAndUser(Project project, User user);
}

