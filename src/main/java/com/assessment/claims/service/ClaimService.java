package com.assessment.claims.service;

import com.assessment.claims.api.dto.*;
import com.assessment.claims.domain.*;
import com.assessment.claims.repository.ClaimRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClaimService {
    private final ClaimRepository repository;
    private final ClaimEventPublisher events;

    public ClaimService(ClaimRepository repository, ClaimEventPublisher events) {
        this.repository = repository; this.events = events;
    }

    public Claim create(CreateClaimRequest r) {
        Claim c = new Claim();
        c.setClaimantName(r.claimantName()); c.setClaimantEmail(r.claimantEmail());
        c.setType(r.type()); c.setMarket(r.market()); c.setIncidentDescription(r.incidentDescription());
        c.setIncidentDate(r.incidentDate()); c.setEstimatedAmount(r.estimatedAmount());
        c.setStatus(ClaimStatus.SUBMITTED);
        Claim saved = repository.save(c); events.publish(saved, "CLAIM_SUBMITTED"); return saved;
    }

    @Transactional(readOnly=true)
    public Claim get(String id) { return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Claim not found: " + id)); }

    @Transactional(readOnly=true)
    public List<Claim> all() { return repository.findAll(); }

    public Claim assign(String id, AssignClaimRequest r) {
        Claim c = get(id);
        requireStatus(c, ClaimStatus.SUBMITTED, ClaimStatus.UNDER_REVIEW);
        c.setAssignedOfficer(r.officerName().trim()); c.setStatus(ClaimStatus.UNDER_REVIEW);
        events.publish(c, "CLAIM_ASSIGNED"); return c;
    }

    public Claim requestInfo(String id, InfoRequest r) {
        Claim c = get(id); requireStatus(c, ClaimStatus.UNDER_REVIEW);
        c.setAdditionalInfoRequest(r.message()); c.setStatus(ClaimStatus.ADDITIONAL_INFO_REQUIRED);
        events.publish(c, "ADDITIONAL_INFO_REQUESTED"); return c;
    }

    public Claim submitInfo(String id, InfoResponse r) {
        Claim c = get(id); requireStatus(c, ClaimStatus.ADDITIONAL_INFO_REQUIRED);
        c.setClaimantResponse(r.response()); c.setStatus(ClaimStatus.UNDER_REVIEW);
        events.publish(c, "ADDITIONAL_INFO_RECEIVED"); return c;
    }

    public Claim assess(String id, AssessmentRequest r) {
        Claim c = get(id); requireStatus(c, ClaimStatus.UNDER_REVIEW);
        c.setAssessmentNotes(r.notes()); return c;
    }

    public Claim decide(String id, boolean approve, DecisionRequest r) {
        Claim c = get(id); requireStatus(c, ClaimStatus.UNDER_REVIEW);
        c.setDecisionReason(r.reason());
        if (approve) {
            if (r.approvedAmount() == null) throw new IllegalArgumentException("approvedAmount is required for approval");
            if (r.approvedAmount().compareTo(c.getEstimatedAmount()) > 0)
                throw new IllegalArgumentException("approvedAmount cannot exceed estimatedAmount in this assessment");
            c.setApprovedAmount(r.approvedAmount()); c.setStatus(ClaimStatus.APPROVED);
        } else {
            c.setApprovedAmount(null); c.setStatus(ClaimStatus.REJECTED);
        }
        events.publish(c, approve ? "CLAIM_APPROVED" : "CLAIM_REJECTED"); return c;
    }

    public Claim settle(String id) {
        Claim c = get(id); requireStatus(c, ClaimStatus.APPROVED);
        c.setStatus(ClaimStatus.SETTLED); events.publish(c, "CLAIM_SETTLED"); return c;
    }

    @Transactional(readOnly=true)
    public Map<String,Object> dashboard() {
        List<Claim> claims = repository.findAll();
        Map<String,Long> byStatus = claims.stream().collect(Collectors.groupingBy(c -> c.getStatus().name(), Collectors.counting()));
        BigDecimal exposure = claims.stream()
            .filter(c -> c.getStatus() != ClaimStatus.REJECTED && c.getStatus() != ClaimStatus.SETTLED)
            .map(Claim::getEstimatedAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String,Long> workload = claims.stream().filter(c -> c.getAssignedOfficer()!=null)
            .collect(Collectors.groupingBy(Claim::getAssignedOfficer, Collectors.counting()));
        return Map.of("totalClaims", claims.size(), "claimsByStatus", byStatus,
            "outstandingEstimatedExposure", exposure, "officerWorkload", workload);
    }

    private void requireStatus(Claim c, ClaimStatus... allowed) {
        if (Arrays.stream(allowed).noneMatch(s -> s == c.getStatus()))
            throw new IllegalStateException("Operation not allowed for claim status " + c.getStatus());
    }
}
