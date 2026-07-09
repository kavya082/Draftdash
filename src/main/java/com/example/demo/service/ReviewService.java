package com.example.demo.service;

import com.example.demo.dto.ReviewCycleResponseDto;
import com.example.demo.dto.ReviewDecisionDto;
import com.example.demo.exception.BusinessValidationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.*;
import com.example.demo.repository.DocumentRepository;
import com.example.demo.repository.DocumentVersionRepository;
import com.example.demo.repository.ReviewCycleRepository;
import com.example.demo.repository.SystemUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewCycleRepository reviewCycleRepository;
    private final SystemUserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository versionRepository;
    private final AuditLogService auditLogService;

    public ReviewService(
            ReviewCycleRepository reviewCycleRepository,
            SystemUserRepository userRepository,
            DocumentRepository documentRepository,
            DocumentVersionRepository versionRepository,
            AuditLogService auditLogService) {

        this.reviewCycleRepository = reviewCycleRepository;
        this.userRepository = userRepository;
        this.documentRepository = documentRepository;
        this.versionRepository = versionRepository;
        this.auditLogService = auditLogService;
    }

    public List<ReviewCycleResponseDto> getPendingReviews(String username) {

        SystemUser reviewer = findUserByUsername(username);

        return reviewCycleRepository
                .findByAssignedReviewerAndDecision(reviewer, ReviewDecision.PENDING)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<ReviewCycleResponseDto> getAllPendingReviews() {

        return reviewCycleRepository
                .findByDecisionOrderByOpenedAtDesc(ReviewDecision.PENDING)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ReviewCycleResponseDto getReviewById(Long reviewId) {

        return reviewCycleRepository.findById(reviewId)
                .map(this::toDto)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Review cycle not found."));
    }

    @Transactional
    public ReviewCycleResponseDto finalizeReview(
            Long reviewId,
            ReviewDecisionDto dto,
            String username) {

        ReviewCycle cycle = reviewCycleRepository.findById(reviewId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Review cycle not found."));

        SystemUser user = findUserByUsername(username);

        if (!cycle.getAssignedReviewer().getId().equals(user.getId())) {
            throw new BusinessValidationException(
                    "Only the assigned reviewer may finalize this review.");
        }

        if (cycle.getDecision() != ReviewDecision.PENDING) {
            throw new BusinessValidationException(
                    "Review decision has already been finalized.");
        }

        if (dto.getDecision() == ReviewDecision.REJECTED &&
                (dto.getFeedbackNotes() == null ||
                        dto.getFeedbackNotes().isBlank())) {

            throw new BusinessValidationException(
                    "Feedback notes are required when rejecting a review.");
        }

        cycle.setDecision(dto.getDecision());
        cycle.setFeedbackNotes(dto.getFeedbackNotes());
        cycle.setClosedAt(LocalDateTime.now());

        reviewCycleRepository.save(cycle);

        DocumentVersion version = cycle.getVersion();

        version.setVersionStatus(
                dto.getDecision() == ReviewDecision.APPROVED
                        ? VersionStatus.APPROVED
                        : VersionStatus.REJECTED);

        versionRepository.save(version);

        Document document = version.getDocument();

        document.setCurrentStatus(
                dto.getDecision() == ReviewDecision.APPROVED
                        ? DocumentStatus.APPROVED
                        : DocumentStatus.REJECTED);

        documentRepository.save(document);

        auditLogService.recordAction(
                user.getId(),
                AuditActionType.REVIEW_DECIDED,
                "Document",
                document.getId(),
                "Review " + reviewId + " decided: " + dto.getDecision());

        return toDto(cycle);
    }

    @Transactional
    public ReviewCycleResponseDto escalateReview(
            Long reviewId,
            String username) {

        ReviewCycle cycle = reviewCycleRepository.findById(reviewId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Review cycle not found."));

        if (cycle.getDecision() != ReviewDecision.PENDING) {
            throw new BusinessValidationException(
                    "Only pending reviews can be escalated.");
        }

        SystemUser director = userRepository.findByRole(UserRole.PROJECT_DIRECTOR)
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new BusinessValidationException(
                                "No project director available."));

        cycle.setAssignedReviewer(director);

        reviewCycleRepository.save(cycle);

        auditLogService.recordAction(
                director.getId(),
                AuditActionType.REVIEW_ESCALATED,
                "ReviewCycle",
                cycle.getId(),
                "Escalated review to director.");

        return toDto(cycle);
    }

    private ReviewCycleResponseDto toDto(ReviewCycle cycle) {

        return ReviewCycleResponseDto.builder()
                .id(cycle.getId())
                .documentId(cycle.getVersion().getDocument().getId())
                .documentTitle(cycle.getVersion().getDocument().getTitle())
                .versionId(cycle.getVersion().getId())
                .versionNumber(cycle.getVersion().getVersionNumber())
                .reviewerUsername(cycle.getAssignedReviewer().getUsername())
                .decision(cycle.getDecision())
                .feedbackNotes(cycle.getFeedbackNotes())
                .openedAt(cycle.getOpenedAt())
                .closedAt(cycle.getClosedAt())
                .build();
    }

    private SystemUser findUserByUsername(String username) {

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));
    }
}
