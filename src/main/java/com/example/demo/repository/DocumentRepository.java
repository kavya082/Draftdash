package com.example.demo.repository;

import com.example.demo.model.Document;
import com.example.demo.model.DocumentStatus;
import com.example.demo.model.SystemUser;
import com.example.demo.model.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByWorkspace(Workspace workspace);
    List<Document> findByCreatedBy(SystemUser user);
    List<Document> findByCurrentStatus(DocumentStatus status);
    long countByCurrentStatus(DocumentStatus status);
    List<Document> findByWorkspaceIdAndCurrentStatus(Long wsId, DocumentStatus status);
    List<Document> findByWorkspaceId(Long wsId);
}
