package com.assessment.claims.api.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record DecisionRequest(@NotBlank String reason, @DecimalMin("0.01") BigDecimal approvedAmount) {}
