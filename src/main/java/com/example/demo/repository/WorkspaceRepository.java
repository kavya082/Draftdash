package com.example.demo.repository;

import com.example.demo.model.SystemUser;
import com.example.demo.model.Workspace;
import com.example.demo.model.WorkspaceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WorkspaceRepository extends JpaRepository<Workspace, Long> {
    List<Workspace> findByOwner(SystemUser owner);
    List<Workspace> findByStatus(WorkspaceStatus status);

    @Query("SELECT w FROM Workspace w WHERE w.status = 'ACTIVE'")
    List<Workspace> findAllActive();
}
