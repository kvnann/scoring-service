package com.intech.scoring.condition;

import com.intech.scoring.dto.ConditionResult;
import com.intech.scoring.dto.Customer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class AccountBalanceConditionTest {

    private final AccountBalanceCondition condition =
            new AccountBalanceCondition(new BigDecimal("2000"), new BigDecimal("2.0"));

    @Test
    void passesAndComputesEligibleAmountWhenBalanceMeetsMinimum() {
        Customer customer = Customer.builder().accountBalance(new BigDecimal("3000")).build();

        ConditionResult result = condition.evaluate(customer);

        assertThat(result.isPassed()).isTrue();
        assertThat(result.getEligibleAmount()).isEqualByComparingTo("6000.0");
    }

    @Test
    void failsWhenBalanceBelowMinimum() {
        Customer customer = Customer.builder().accountBalance(new BigDecimal("1000")).build();

        ConditionResult result = condition.evaluate(customer);

        assertThat(result.isPassed()).isFalse();
    }

    @Test
    void isOptionalCondition() {
        assertThat(condition.isRequired()).isFalse();
    }
}
