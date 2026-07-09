package com.example.demo.dto;

import com.example.demo.model.WorkspaceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceResponseDto {
    private Long id;
    private String name;
    private String description;
    private int capacityLimit;
    private WorkspaceStatus status;
    private String ownerUsername;
    private LocalDateTime createdAt;
}
