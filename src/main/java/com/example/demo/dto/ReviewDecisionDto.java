package com.example.demo.dto;

import com.example.demo.model.ReviewDecision;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDecisionDto {
    @NotNull
    private ReviewDecision decision;

    private String feedbackNotes;
}
