package com.intech.scoring.condition;

import com.intech.scoring.dto.ConditionResult;
import com.intech.scoring.dto.Customer;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

// Disabled by default; the README uses it as the example for adding a condition.
public class HasDefaultHistoryCondition implements Condition {

    private final boolean failIfHasDefault;

    public HasDefaultHistoryCondition(boolean failIfHasDefault) {
        this.failIfHasDefault = failIfHasDefault;
    }

    @Override
    public String getId() {
        return "DefaultHistory";
    }

    @Override
    public String getName() {
        return "Default History Check";
    }

    @Override
    public int getPriority() {
        return 1;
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

        if (failIfHasDefault && customer.isHasDefaultHistory()) {
            return ConditionResult.failure("Customer has a history of loan defaults");
        }

        return ConditionResult.success(BigDecimal.ZERO, "Customer has no history of loan defaults");
    }

    @Override
    public Map<String, Object> getConfiguration() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("failIfHasDefault", failIfHasDefault);
        return config;
    }
}
