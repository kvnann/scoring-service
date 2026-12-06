package com.intech.scoring.service;

import com.intech.scoring.condition.Condition;
import com.intech.scoring.condition.ConditionFactory;
import com.intech.scoring.dto.ConditionResult;
import com.intech.scoring.dto.Customer;
import com.intech.scoring.dto.ScoringResult;
import com.intech.scoring.repository.ScoringResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoringServiceImplTest {

    @Mock
    private ConditionFactory conditionFactory;

    @Mock
    private ScoringResultRepository scoringResultRepository;

    @Mock
    private ScoringMetricsService metrics;

    @Mock
    private Condition condition;

    private ScoringServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ScoringServiceImpl(conditionFactory, scoringResultRepository, metrics);
    }

    private void stubCondition(boolean required) {
        lenient().when(condition.getId()).thenReturn("MockCondition");
        lenient().when(condition.getName()).thenReturn("MockCondition");
        lenient().when(condition.getPriority()).thenReturn(1);
        lenient().when(condition.isRequired()).thenReturn(required);
        lenient().when(condition.getConfiguration()).thenReturn(Map.of());
        when(conditionFactory.createFromDatabase()).thenReturn(List.of(condition));
    }

    @Test
    void validCustomerAndPassedCondition_returnsApprovedResult() {
        stubCondition(true);
        when(condition.evaluate(any())).thenReturn(
                ConditionResult.success(new BigDecimal("10000"), "Condition passed"));

        Customer customer = Customer.builder().salary(new BigDecimal("5000")).build();
        ScoringResult result = service.evaluateCustomer(customer);

        assertThat(result.isApproved()).isTrue();
        assertThat(result.getEligibleAmount()).isEqualByComparingTo("10000");
        assertThat(result.getMessage().toLowerCase()).contains("approved");
    }

    @Test
    void nullCustomer_returnsNotApprovedResult() {
        ScoringResult result = service.evaluateCustomer(null);

        assertThat(result.isApproved()).isFalse();
        assertThat(result.getEligibleAmount()).isEqualByComparingTo("0");
        assertThat(result.getMessage()).isEqualTo("Customer information is missing");
    }

    @Test
    void requiredConditionFails_returnsNotApproved() {
        stubCondition(true);
        when(condition.evaluate(any())).thenReturn(ConditionResult.failure("Condition failed"));

        Customer customer = Customer.builder().salary(new BigDecimal("3000")).build();
        ScoringResult result = service.evaluateCustomer(customer);

        assertThat(result.isApproved()).isFalse();
        assertThat(result.getMessage()).isEqualTo("Customer not approved");
    }

    @Test
    void conditionThrowsException_handledGracefully() {
        stubCondition(false);
        when(condition.evaluate(any())).thenThrow(new RuntimeException("Unexpected error"));

        Customer customer = Customer.builder().salary(new BigDecimal("4500")).build();
        ScoringResult result = service.evaluateCustomer(customer);

        assertThat(result.isApproved()).isFalse();
        assertThat(result.getMessage()).isEqualTo("Customer not approved");
        assertThat(result.getConditionResults()).hasSize(1);
        assertThat(result.getConditionResults().get(0).getResult().isPassed()).isFalse();
        assertThat(result.getConditionResults().get(0).getResult().getMessage())
                .contains("Error during evaluation");
    }
}
