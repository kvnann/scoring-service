package com.intech.scoring.condition;

import com.intech.scoring.dto.ConditionResult;
import com.intech.scoring.dto.Customer;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class LoanCountLimitCondition implements Condition {

    private final int maxLoanCount;

    public LoanCountLimitCondition(int maxLoanCount) {
        this.maxLoanCount = maxLoanCount;
    }

    @Override
    public String getId() {
        return "LoanCountLimit";
    }

    @Override
    public String getName() {
        return "Maximum Loan Count Check";
    }

    @Override
    public int getPriority() {
        return 2;
    }

    @Override
    public boolean isRequired() {
        return true;
    }

    @Override
    public ConditionResult evaluate(Customer customer) {
        if (customer == null) {
            return ConditionResult.failure("Customer information is missing");
        }

        if (customer.getLoanCount() >= maxLoanCount) {
            return ConditionResult.failure(
                    "Customer already has %d active loans, exceeding the maximum of %d"
                            .formatted(customer.getLoanCount(), maxLoanCount));
        }

        int remainingLoans = maxLoanCount - customer.getLoanCount();
        return ConditionResult.success(
                BigDecimal.ZERO,
                "Customer has %d active loans, below the maximum of %d (can take %d more)"
                        .formatted(customer.getLoanCount(), maxLoanCount, remainingLoans));
    }

    @Override
    public Map<String, Object> getConfiguration() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("MaxLoanCount", maxLoanCount);
        return config;
    }
}
