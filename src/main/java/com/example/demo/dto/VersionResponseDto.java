package com.example.demo.dto;

import com.example.demo.model.ReviewDecision;
import com.example.demo.model.VersionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VersionResponseDto {
    private Long id;
    private Long documentId;
    private String documentTitle;
    private int versionNumber;
    private String contentDelta;
    private String commitMessage;
    private VersionStatus versionStatus;
    private String authorUsername;
    private LocalDateTime createdAt;
    private ReviewDecision reviewDecision;
    private String reviewerUsername;
}
