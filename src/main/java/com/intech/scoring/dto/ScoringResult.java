package com.intech.scoring.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ScoringResult {

    private boolean approved;

    private BigDecimal eligibleAmount = BigDecimal.ZERO;

    private String message;

    private List<ConditionEvaluationDetail> conditionResults = new ArrayList<>();
}
