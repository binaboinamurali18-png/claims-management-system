package com.assessment.claims.api;

import com.assessment.claims.api.dto.*;
import com.assessment.claims.domain.Claim;
import com.assessment.claims.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ClaimController {
    private final ClaimService service;
    public ClaimController(ClaimService service) { this.service = service; }

    @PostMapping("/claims") @ResponseStatus(HttpStatus.CREATED)
    public Claim create(@Valid @RequestBody CreateClaimRequest request) { return service.create(request); }

    @GetMapping("/claims") public List<Claim> all() { return service.all(); }
    @GetMapping("/claims/{id}") public Claim get(@PathVariable String id) { return service.get(id); }
    @PostMapping("/claims/{id}/assignment") public Claim assign(@PathVariable String id, @Valid @RequestBody AssignClaimRequest r) { return service.assign(id,r); }
    @PostMapping("/claims/{id}/additional-info-requests") public Claim requestInfo(@PathVariable String id, @Valid @RequestBody InfoRequest r) { return service.requestInfo(id,r); }
    @PostMapping("/claims/{id}/additional-info") public Claim submitInfo(@PathVariable String id, @Valid @RequestBody InfoResponse r) { return service.submitInfo(id,r); }
    @PostMapping("/claims/{id}/assessment") public Claim assess(@PathVariable String id, @Valid @RequestBody AssessmentRequest r) { return service.assess(id,r); }
    @PostMapping("/claims/{id}/approve") public Claim approve(@PathVariable String id, @Valid @RequestBody DecisionRequest r) { return service.decide(id,true,r); }
    @PostMapping("/claims/{id}/reject") public Claim reject(@PathVariable String id, @Valid @RequestBody DecisionRequest r) { return service.decide(id,false,r); }
    @PostMapping("/claims/{id}/settle") public Claim settle(@PathVariable String id) { return service.settle(id); }
    @GetMapping("/dashboard") public Map<String,Object> dashboard() { return service.dashboard(); }
}
