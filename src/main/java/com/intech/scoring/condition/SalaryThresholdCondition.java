package com.intech.scoring.condition;

import com.intech.scoring.dto.ConditionResult;
import com.intech.scoring.dto.Customer;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class SalaryThresholdCondition implements Condition {

    private final BigDecimal minimumSalary;
    private final BigDecimal salaryMultiplier;

    public SalaryThresholdCondition(BigDecimal minimumSalary, BigDecimal salaryMultiplier) {
        this.minimumSalary = minimumSalary;
        this.salaryMultiplier = salaryMultiplier;
    }

    @Override
    public String getId() {
        return "SalaryThreshold";
    }

    @Override
    public String getName() {
        return "Minimum Salary Requirement";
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
        if (customer == null || customer.getSalary() == null) {
            return ConditionResult.failure("Customer information is missing");
        }

        if (customer.getSalary().compareTo(minimumSalary) < 0) {
            return ConditionResult.failure(
                    "Salary (%s) is below the minimum requirement of %s"
                            .formatted(customer.getSalary(), minimumSalary));
        }

        BigDecimal eligibleAmount = customer.getSalary().multiply(salaryMultiplier);

        return ConditionResult.success(
                eligibleAmount,
                "Customer salary of %s qualifies for a loan up to %s"
                        .formatted(customer.getSalary(), eligibleAmount));
    }

    @Override
    public Map<String, Object> getConfiguration() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("MinimumSalary", minimumSalary);
        config.put("SalaryMultiplier", salaryMultiplier);
        return config;
    }
}
