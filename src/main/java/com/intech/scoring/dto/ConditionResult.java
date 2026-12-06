package com.intech.scoring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConditionResult {

    private boolean passed;

    private BigDecimal eligibleAmount = BigDecimal.ZERO;

    private String message;

    public static ConditionResult success(BigDecimal eligibleAmount, String message) {
        return new ConditionResult(true, eligibleAmount == null ? BigDecimal.ZERO : eligibleAmount, message);
    }

    public static ConditionResult failure(String message) {
        return new ConditionResult(false, BigDecimal.ZERO, message);
    }
}
