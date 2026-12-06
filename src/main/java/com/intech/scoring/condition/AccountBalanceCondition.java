package com.intech.scoring.condition;

import com.intech.scoring.dto.ConditionResult;
import com.intech.scoring.dto.Customer;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class AccountBalanceCondition implements Condition {

    private final BigDecimal minimumBalance;
    private final BigDecimal balanceMultiplier;

    public AccountBalanceCondition(BigDecimal minimumBalance, BigDecimal balanceMultiplier) {
        this.minimumBalance = minimumBalance;
        this.balanceMultiplier = balanceMultiplier;
    }

    @Override
    public String getId() {
        return "AccountBalance";
    }

    @Override
    public String getName() {
        return "Minimum Account Balance Check";
    }

    @Override
    public int getPriority() {
        return 3;
    }

    @Override
    public boolean isRequired() {
        return false;
    }

    @Override
    public ConditionResult evaluate(Customer customer) {
        if (customer == null || customer.getAccountBalance() == null) {
            return ConditionResult.failure("Customer information is missing");
        }

        if (customer.getAccountBalance().compareTo(minimumBalance) < 0) {
            return ConditionResult.failure(
                    "Account balance (%s) is below the minimum requirement of %s"
                            .formatted(customer.getAccountBalance(), minimumBalance));
        }

        BigDecimal eligibleAmountFromBalance = customer.getAccountBalance().multiply(balanceMultiplier);

        return ConditionResult.success(
                eligibleAmountFromBalance,
                "Account balance of %s allows for additional %s in loan amount"
                        .formatted(customer.getAccountBalance(), eligibleAmountFromBalance));
    }

    @Override
    public Map<String, Object> getConfiguration() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("minimumBalance", minimumBalance);
        config.put("balanceMultiplier", balanceMultiplier);
        return config;
    }
}
