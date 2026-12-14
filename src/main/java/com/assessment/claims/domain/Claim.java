package com.assessment.claims.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "claims", indexes = {
    @Index(name = "idx_claim_status", columnList = "status"),
    @Index(name = "idx_claim_officer", columnList = "assignedOfficer")
})
public class Claim {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Column(nullable = false) private String claimantName;
    @Column(nullable = false) private String claimantEmail;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ClaimType type;
    @Column(nullable = false) private String market;
    @Column(nullable = false, length = 2000) private String incidentDescription;
    @Column(nullable = false) private LocalDate incidentDate;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal estimatedAmount;
    @Column(precision = 14, scale = 2) private BigDecimal approvedAmount;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ClaimStatus status;
    private String assignedOfficer;
    private String additionalInfoRequest;
    @Column(length = 2000) private String claimantResponse;
    @Column(length = 2000) private String assessmentNotes;
    private String decisionReason;
    @Column(nullable = false) private Instant createdAt;
    @Column(nullable = false) private Instant updatedAt;
    @Version private Long version;

    @PrePersist void onCreate() { createdAt = Instant.now(); updatedAt = createdAt; }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }

    public String getId() { return id; }
    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String v) { claimantName = v; }
    public String getClaimantEmail() { return claimantEmail; }
    public void setClaimantEmail(String v) { claimantEmail = v; }
    public ClaimType getType() { return type; }
    public void setType(ClaimType v) { type = v; }
    public String getMarket() { return market; }
    public void setMarket(String v) { market = v; }
    public String getIncidentDescription() { return incidentDescription; }
    public void setIncidentDescription(String v) { incidentDescription = v; }
    public LocalDate getIncidentDate() { return incidentDate; }
    public void setIncidentDate(LocalDate v) { incidentDate = v; }
    public BigDecimal getEstimatedAmount() { return estimatedAmount; }
    public void setEstimatedAmount(BigDecimal v) { estimatedAmount = v; }
    public BigDecimal getApprovedAmount() { return approvedAmount; }
    public void setApprovedAmount(BigDecimal v) { approvedAmount = v; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus v) { status = v; }
    public String getAssignedOfficer() { return assignedOfficer; }
    public void setAssignedOfficer(String v) { assignedOfficer = v; }
    public String getAdditionalInfoRequest() { return additionalInfoRequest; }
    public void setAdditionalInfoRequest(String v) { additionalInfoRequest = v; }
    public String getClaimantResponse() { return claimantResponse; }
    public void setClaimantResponse(String v) { claimantResponse = v; }
    public String getAssessmentNotes() { return assessmentNotes; }
    public void setAssessmentNotes(String v) { assessmentNotes = v; }
    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String v) { decisionReason = v; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
