package com.example.demo.repository;

import com.example.demo.model.DocumentVersion;
import com.example.demo.model.ReviewCycle;
import com.example.demo.model.ReviewDecision;
import com.example.demo.model.SystemUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewCycleRepository extends JpaRepository<ReviewCycle, Long> {
    List<ReviewCycle> findByAssignedReviewerAndDecision(SystemUser reviewer, ReviewDecision decision);
    Optional<ReviewCycle> findByVersion(DocumentVersion version);
    List<ReviewCycle> findByDecisionOrderByOpenedAtDesc(ReviewDecision decision);
    long countByDecision(ReviewDecision decision);
    boolean existsByVersionAndDecision(DocumentVersion version, ReviewDecision decision);
}
