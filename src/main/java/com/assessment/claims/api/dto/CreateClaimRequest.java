package com.assessment.claims.api.dto;

import com.assessment.claims.domain.ClaimType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateClaimRequest(
    @NotBlank String claimantName,
    @NotBlank @Email String claimantEmail,
    @NotNull ClaimType type,
    @NotBlank String market,
    @NotBlank @Size(max=2000) String incidentDescription,
    @NotNull @PastOrPresent LocalDate incidentDate,
    @NotNull @DecimalMin("0.01") BigDecimal estimatedAmount
) {}
