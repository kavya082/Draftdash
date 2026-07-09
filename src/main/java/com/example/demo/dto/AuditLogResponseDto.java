package com.example.demo.dto;

import com.example.demo.model.AuditActionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponseDto {
    private Long id;
    private String actorUsername;
    private AuditActionType actionType;
    private String targetEntity;
    private Long targetId;
    private String description;
    private LocalDateTime performedAt;
}
