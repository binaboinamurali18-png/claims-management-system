package com.assessment.claims.api.dto;
import jakarta.validation.constraints.NotBlank;
public record AssessmentRequest(@NotBlank String notes) {}
