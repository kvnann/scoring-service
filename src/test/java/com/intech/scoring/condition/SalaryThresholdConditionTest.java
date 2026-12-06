package com.intech.scoring.condition;

import com.intech.scoring.dto.ConditionResult;
import com.intech.scoring.dto.Customer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class SalaryThresholdConditionTest {

    private final SalaryThresholdCondition condition =
            new SalaryThresholdCondition(new BigDecimal("5000"), new BigDecimal("1.2"));

    @Test
    void passesAndComputesEligibleAmountWhenSalaryMeetsThreshold() {
        Customer customer = Customer.builder().salary(new BigDecimal("6000")).build();

        ConditionResult result = condition.evaluate(customer);

        assertThat(result.isPassed()).isTrue();
        assertThat(result.getEligibleAmount()).isEqualByComparingTo("7200.0");
    }

    @Test
    void failsWhenSalaryBelowThreshold() {
        Customer customer = Customer.builder().salary(new BigDecimal("4000")).build();

        ConditionResult result = condition.evaluate(customer);

        assertThat(result.isPassed()).isFalse();
        assertThat(result.getEligibleAmount()).isEqualByComparingTo("0");
    }

    @Test
    void failsGracefullyWhenCustomerIsNull() {
        ConditionResult result = condition.evaluate(null);

        assertThat(result.isPassed()).isFalse();
        assertThat(result.getMessage()).isEqualTo("Customer information is missing");
    }
}
