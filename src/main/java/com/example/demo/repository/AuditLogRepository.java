package com.example.demo.repository;

import com.example.demo.model.AuditActionType;
import com.example.demo.model.AuditLog;
import com.example.demo.model.SystemUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByTargetEntityAndTargetIdOrderByPerformedAtDesc(String targetEntity, Long targetId);
    List<AuditLog> findTop50ByOrderByPerformedAtDesc();
    List<AuditLog> findByActor(SystemUser actor);
    List<AuditLog> findByActionTypeOrderByPerformedAtDesc(AuditActionType actionType);
}
