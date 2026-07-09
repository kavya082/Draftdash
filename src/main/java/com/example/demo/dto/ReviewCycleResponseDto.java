package com.example.demo.dto;

import com.example.demo.model.ReviewDecision;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewCycleResponseDto {
    private Long id;
    private Long documentId;
    private String documentTitle;
    private Long versionId;
    private int versionNumber;
    private String reviewerUsername;
    private ReviewDecision decision;
    private String feedbackNotes;
    private LocalDateTime openedAt;
    private LocalDateTime closedAt;
}
