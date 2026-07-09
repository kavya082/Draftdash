package com.example.demo.controller;

import com.example.demo.dto.ReviewCycleResponseDto;
import com.example.demo.dto.ReviewDecisionDto;
import com.example.demo.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('QUALITY_REVIEWER')")
    public ResponseEntity<List<ReviewCycleResponseDto>> pendingReviews(Authentication authentication) {
        return ResponseEntity.ok(reviewService.getPendingReviews(authentication.getName()));
    }

    @GetMapping("/all-pending")
    @PreAuthorize("hasRole('PROJECT_DIRECTOR')")
    public ResponseEntity<List<ReviewCycleResponseDto>> allPendingReviews() {
        return ResponseEntity.ok(reviewService.getAllPendingReviews());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROJECT_DIRECTOR','QUALITY_REVIEWER')")
    public ResponseEntity<ReviewCycleResponseDto> getReview(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getReviewById(id));
    }

    @PostMapping("/{id}/decision")
    @PreAuthorize("hasRole('QUALITY_REVIEWER')")
    public ResponseEntity<ReviewCycleResponseDto> decideReview(@PathVariable Long id,
                                                               @Valid @RequestBody ReviewDecisionDto dto,
                                                               Authentication authentication) {
        return ResponseEntity.ok(reviewService.finalizeReview(id, dto, authentication.getName()));
    }

    @PostMapping("/{id}/escalate")
    @PreAuthorize("hasAnyRole('QUALITY_REVIEWER','PROJECT_DIRECTOR')")
    public ResponseEntity<ReviewCycleResponseDto> escalateReview(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(reviewService.escalateReview(id, authentication.getName()));
    }
}
