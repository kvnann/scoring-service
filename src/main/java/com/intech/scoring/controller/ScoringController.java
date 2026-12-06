package com.intech.scoring.controller;

import com.intech.scoring.dto.Customer;
import com.intech.scoring.dto.ScoringResult;
import com.intech.scoring.service.ScoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scoring")
@Tag(name = "Scoring", description = "Customer loan-eligibility scoring")
public class ScoringController {

    private static final Logger log = LoggerFactory.getLogger(ScoringController.class);

    private final ScoringService scoringService;

    public ScoringController(ScoringService scoringService) {
        this.scoringService = scoringService;
    }

    @PostMapping("/evaluate")
    @Operation(summary = "Evaluate a customer for loan eligibility")
    public ResponseEntity<ScoringResult> evaluateCustomer(@RequestBody Customer customer) {
        log.info("Received customer evaluation request");
        ScoringResult result = scoringService.evaluateCustomer(customer);
        return ResponseEntity.ok(result);
    }
}
