package com.example.demo.service;

import com.example.demo.dto.AuditLogResponseDto;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.AuditActionType;
import com.example.demo.model.AuditLog;
import com.example.demo.model.SystemUser;
import com.example.demo.repository.AuditLogRepository;
import com.example.demo.repository.SystemUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditLogService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;
    private final SystemUserRepository systemUserRepository;

    public AuditLogService(AuditLogRepository auditLogRepository,
                           SystemUserRepository systemUserRepository) {
        this.auditLogRepository = auditLogRepository;
        this.systemUserRepository = systemUserRepository;
    }

    @Transactional
    public void recordAction(Long actorId, AuditActionType actionType, String targetEntity, Long targetId, String description) {
        try {
            SystemUser actor = systemUserRepository.findById(actorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Actor not found."));
            AuditLog log = AuditLog.builder()
                    .actor(actor)
                    .actionType(actionType)
                    .targetEntity(targetEntity)
                    .targetId(targetId)
                    .description(description)
                    .build();
            auditLogRepository.save(log);
        } catch (Exception ex) {
            LOGGER.error("Failed to record audit action", ex);
        }
    }

    public List<AuditLogResponseDto> getAuditTrailForDocument(Long docId) {
        return auditLogRepository.findByTargetEntityAndTargetIdOrderByPerformedAtDesc("Document", docId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<AuditLogResponseDto> getRecentPlatformActivity() {
        return auditLogRepository.findTop50ByOrderByPerformedAtDesc()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private AuditLogResponseDto toDto(AuditLog log) {
        return AuditLogResponseDto.builder()
                .id(log.getId())
                .actorUsername(log.getActor().getUsername())
                .actionType(log.getActionType())
                .targetEntity(log.getTargetEntity())
                .targetId(log.getTargetId())
                .description(log.getDescription())
                .performedAt(log.getPerformedAt())
                .build();
    }
}
