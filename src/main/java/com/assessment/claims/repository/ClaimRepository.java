package com.assessment.claims.repository;

import com.assessment.claims.domain.Claim;
import com.assessment.claims.domain.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, String> {
    List<Claim> findByAssignedOfficerIgnoreCase(String assignedOfficer);
    List<Claim> findByStatus(ClaimStatus status);
}
