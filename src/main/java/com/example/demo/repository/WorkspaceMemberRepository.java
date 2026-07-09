package com.example.demo.repository;

import com.example.demo.model.SystemUser;
import com.example.demo.model.Workspace;
import com.example.demo.model.WorkspaceMember;
import com.example.demo.model.MemberRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, Long> {
    Optional<WorkspaceMember> findByWorkspaceAndUser(Workspace workspace, SystemUser user);
    boolean existsByWorkspaceAndUser(Workspace workspace, SystemUser user);
    long countByWorkspace(Workspace workspace);
    List<WorkspaceMember> findByUser(SystemUser user);
    List<WorkspaceMember> findByWorkspace(Workspace workspace);
    List<WorkspaceMember> findByWorkspaceAndMemberRole(Workspace workspace, MemberRole memberRole);
}
