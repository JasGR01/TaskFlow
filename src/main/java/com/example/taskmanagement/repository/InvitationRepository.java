package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.Invitation;
import com.example.taskmanagement.model.InvitationStatus;
import com.example.taskmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, Long> {
    List<Invitation> findByUserAndStatus(User user, InvitationStatus status);
    List<Invitation> findByUser(User user);
}
