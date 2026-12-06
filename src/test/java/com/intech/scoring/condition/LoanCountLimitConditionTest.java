package com.intech.scoring.condition;

import com.intech.scoring.dto.ConditionResult;
import com.intech.scoring.dto.Customer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoanCountLimitConditionTest {

    private final LoanCountLimitCondition condition = new LoanCountLimitCondition(5);

    @Test
    void passesWhenLoanCountBelowLimit() {
        Customer customer = Customer.builder().loanCount(2).build();

        ConditionResult result = condition.evaluate(customer);

        assertThat(result.isPassed()).isTrue();
    }

    @Test
    void failsWhenLoanCountReachesLimit() {
        Customer customer = Customer.builder().loanCount(5).build();

        ConditionResult result = condition.evaluate(customer);

        assertThat(result.isPassed()).isFalse();
    }

    @Test
    void failsGracefullyWhenCustomerIsNull() {
        ConditionResult result = condition.evaluate(null);

        assertThat(result.isPassed()).isFalse();
        assertThat(result.getMessage()).isEqualTo("Customer information is missing");
    }
}
