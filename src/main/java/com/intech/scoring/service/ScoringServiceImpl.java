package com.intech.scoring.service;

import com.intech.scoring.condition.Condition;
import com.intech.scoring.condition.ConditionFactory;
import com.intech.scoring.dto.ConditionEvaluationDetail;
import com.intech.scoring.dto.ConditionResult;
import com.intech.scoring.dto.Customer;
import com.intech.scoring.dto.ScoringResult;
import com.intech.scoring.entity.ConditionEvaluationEntity;
import com.intech.scoring.entity.ScoringResultEntity;
import com.intech.scoring.repository.ScoringResultRepository;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ScoringServiceImpl implements ScoringService {

    private static final Logger log = LoggerFactory.getLogger(ScoringServiceImpl.class);

    private final ConditionFactory conditionFactory;
    private final ScoringResultRepository scoringResultRepository;
    private final ScoringMetricsService metrics;

    public ScoringServiceImpl(ConditionFactory conditionFactory,
                              ScoringResultRepository scoringResultRepository,
                              ScoringMetricsService metrics) {
        this.conditionFactory = conditionFactory;
        this.scoringResultRepository = scoringResultRepository;
        this.metrics = metrics;
    }

    @Override
    @Transactional
    public ScoringResult evaluateCustomer(Customer customer) {
        metrics.recordScoringRequest();
        log.info("Starting evaluation for customer");

        if (customer == null) {
            log.warn("Customer object is null");
            metrics.recordFailedScoringRequest();

            ScoringResult missing = new ScoringResult();
            missing.setApproved(false);
            missing.setEligibleAmount(BigDecimal.ZERO);
            missing.setMessage("Customer information is missing");
            return missing;
        }

        ScoringResult result = new ScoringResult();
        boolean failedRequiredConditions = false;
        List<BigDecimal> eligibleAmounts = new ArrayList<>();

        List<Condition> sortedConditions = conditionFactory.createFromDatabase().stream()
                .sorted(Comparator.comparingInt(Condition::getPriority))
                .toList();

        for (Condition condition : sortedConditions) {
            Timer.Sample sample = metrics.startConditionTimer();
            try {
                log.debug("Evaluating condition: {}", condition.getName());

                ConditionResult conditionResult = condition.evaluate(customer);

                ConditionEvaluationDetail detail = new ConditionEvaluationDetail();
                detail.setConditionName(condition.getName());
                detail.setRequired(condition.isRequired());
                detail.setResult(conditionResult);
                detail.setConfig(condition.getConfiguration());
                result.getConditionResults().add(detail);

                log.atInfo()
                        .addKeyValue("conditionId", condition.getId())
                        .addKeyValue("conditionName", condition.getName())
                        .addKeyValue("passed", conditionResult.isPassed())
                        .addKeyValue("eligibleAmount", conditionResult.getEligibleAmount())
                        .log("Condition {} evaluation: {}. Message: {}",
                                condition.getName(),
                                conditionResult.isPassed() ? "Passed" : "Failed",
                                conditionResult.getMessage());

                if (!conditionResult.isPassed() && condition.isRequired()) {
                    log.warn("Required condition {} failed", condition.getName());
                    failedRequiredConditions = true;
                    break;
                }

                if (conditionResult.isPassed()
                        && conditionResult.getEligibleAmount() != null
                        && conditionResult.getEligibleAmount().compareTo(BigDecimal.ZERO) > 0) {
                    eligibleAmounts.add(conditionResult.getEligibleAmount());
                }
            } catch (Exception ex) {
                metrics.recordConditionError(condition.getName());
                log.error("Error evaluating condition {}: {}", condition.getId(), ex.getMessage(), ex);

                ConditionResult errorResult =
                        ConditionResult.failure("Error during evaluation: " + ex.getMessage());

                ConditionEvaluationDetail detail = new ConditionEvaluationDetail();
                detail.setConditionName(condition.getName());
                detail.setRequired(condition.isRequired());
                detail.setResult(errorResult);
                result.getConditionResults().add(detail);

                if (condition.isRequired()) {
                    failedRequiredConditions = true;
                    break;
                }
            } finally {
                metrics.stopConditionTimer(sample, condition.getName());
            }
        }

        boolean anyPassed = result.getConditionResults().stream()
                .anyMatch(r -> r.getResult().isPassed());
        result.setApproved(!failedRequiredConditions && anyPassed);

        if (result.isApproved() && !eligibleAmounts.isEmpty()) {
            BigDecimal minAmount = eligibleAmounts.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
            result.setEligibleAmount(minAmount);
            result.setMessage("Customer approved for a loan up to " + minAmount);
            metrics.recordSuccessfulScoringRequest();
        } else if (result.isApproved()) {
            result.setMessage("Customer approved but no specific amount determined");
            metrics.recordSuccessfulScoringRequest();
        } else {
            result.setMessage("Customer not approved");
            metrics.recordFailedScoringRequest();
        }

        log.atInfo()
                .addKeyValue("approved", result.isApproved())
                .addKeyValue("eligibleAmount", result.getEligibleAmount())
                .log("Evaluation completed. Result: {}. Eligible amount: {}",
                        result.isApproved() ? "Approved" : "Not Approved",
                        result.getEligibleAmount());

        persist(result);
        return result;
    }

    private void persist(ScoringResult result) {
        ScoringResultEntity entity = new ScoringResultEntity();
        entity.setApproved(result.isApproved());
        entity.setEligibleAmount(result.getEligibleAmount());
        entity.setMessage(result.getMessage());

        for (ConditionEvaluationDetail detail : result.getConditionResults()) {
            ConditionEvaluationEntity evaluation = new ConditionEvaluationEntity();
            evaluation.setConditionName(detail.getConditionName());
            evaluation.setRequired(detail.isRequired());
            evaluation.setPassed(detail.getResult().isPassed());
            evaluation.setEligibleAmount(detail.getResult().getEligibleAmount());
            evaluation.setMessage(detail.getResult().getMessage());
            evaluation.setParameters(detail.getConfig());
            entity.addConditionEvaluation(evaluation);
        }

        scoringResultRepository.save(entity);
    }
}
