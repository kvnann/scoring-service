package com.intech.scoring.condition;

import com.intech.scoring.dto.ConditionResult;
import com.intech.scoring.dto.Customer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HasDefaultHistoryConditionTest {

    private final HasDefaultHistoryCondition condition = new HasDefaultHistoryCondition(true);

    @Test
    void failsWhenCustomerHasDefaultHistory() {
        Customer customer = Customer.builder().hasDefaultHistory(true).build();

        ConditionResult result = condition.evaluate(customer);

        assertThat(result.isPassed()).isFalse();
        assertThat(result.getMessage()).contains("default");
    }

    @Test
    void passesWhenCustomerHasNoDefaultHistory() {
        Customer customer = Customer.builder().hasDefaultHistory(false).build();

        ConditionResult result = condition.evaluate(customer);

        assertThat(result.isPassed()).isTrue();
    }

    @Test
    void passesWhenCheckDisabledEvenWithDefaultHistory() {
        HasDefaultHistoryCondition lenient = new HasDefaultHistoryCondition(false);
        Customer customer = Customer.builder().hasDefaultHistory(true).build();

        ConditionResult result = lenient.evaluate(customer);

        assertThat(result.isPassed()).isTrue();
    }
}
