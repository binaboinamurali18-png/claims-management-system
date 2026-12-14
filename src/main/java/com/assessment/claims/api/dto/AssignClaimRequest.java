package com.assessment.claims.api.dto;
import jakarta.validation.constraints.NotBlank;
public record AssignClaimRequest(@NotBlank String officerName) {}
