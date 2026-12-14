package com.assessment.claims.api.dto;
import jakarta.validation.constraints.NotBlank;
public record InfoResponse(@NotBlank String response) {}
