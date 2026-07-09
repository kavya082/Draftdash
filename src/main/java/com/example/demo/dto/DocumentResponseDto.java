package com.example.demo.dto;

import com.example.demo.model.DocumentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponseDto {
    private Long id;
    private String title;
    private Long workspaceId;
    private String workspaceName;
    private DocumentStatus currentStatus;
    private String createdByUsername;
    private String lastModifiedByUsername;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
