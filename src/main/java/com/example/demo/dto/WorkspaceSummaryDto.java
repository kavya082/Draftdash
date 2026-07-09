package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceSummaryDto {
    private Long workspaceId;
    private String name;
    private long memberCount;
    private long totalDocuments;
    private long draftCount;
    private long inReviewCount;
    private long approvedCount;
    private long rejectedCount;
    private long archivedCount;
}
