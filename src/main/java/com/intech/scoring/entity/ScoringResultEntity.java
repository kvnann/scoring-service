package com.intech.scoring.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "scoring_results")
public class ScoringResultEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "is_approved", nullable = false)
    private boolean approved;

    @Column(name = "eligible_amount")
    private BigDecimal eligibleAmount;

    @Column(name = "message")
    private String message;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "scoringResult", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ConditionEvaluationEntity> conditionEvaluations = new ArrayList<>();

    public void addConditionEvaluation(ConditionEvaluationEntity evaluation) {
        evaluation.setScoringResult(this);
        conditionEvaluations.add(evaluation);
    }
}
