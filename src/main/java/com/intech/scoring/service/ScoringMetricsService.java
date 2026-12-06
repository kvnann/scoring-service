package com.intech.scoring.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class ScoringMetricsService {

    private static final Duration[] CONDITION_SLOS = {
            Duration.ofMillis(1), Duration.ofMillis(5), Duration.ofMillis(10),
            Duration.ofMillis(50), Duration.ofMillis(100), Duration.ofMillis(500),
            Duration.ofSeconds(1), Duration.ofSeconds(5)
    };

    private final MeterRegistry registry;
    private final Counter totalScoringRequests;
    private final Counter successfulScoringRequests;
    private final Counter failedScoringRequests;

    public ScoringMetricsService(MeterRegistry registry) {
        this.registry = registry;
        this.totalScoringRequests = Counter.builder("scoring.requests")
                .description("Total number of scoring requests processed")
                .register(registry);
        this.successfulScoringRequests = Counter.builder("scoring.requests.successful")
                .description("Number of scoring requests that resulted in approval")
                .register(registry);
        this.failedScoringRequests = Counter.builder("scoring.requests.failed")
                .description("Number of scoring requests that resulted in rejection")
                .register(registry);
    }

    public void recordScoringRequest() {
        totalScoringRequests.increment();
    }

    public void recordSuccessfulScoringRequest() {
        successfulScoringRequests.increment();
    }

    public void recordFailedScoringRequest() {
        failedScoringRequests.increment();
    }

    public void recordConditionError(String conditionName) {
        Counter.builder("scoring.condition.errors")
                .description("Number of errors during condition evaluation")
                .tag("condition_name", conditionName)
                .register(registry)
                .increment();
    }

    public Timer.Sample startConditionTimer() {
        return Timer.start(registry);
    }

    public void stopConditionTimer(Timer.Sample sample, String conditionName) {
        Timer timer = Timer.builder("scoring.condition.evaluation")
                .description("Time spent evaluating conditions in seconds")
                .tag("condition_name", conditionName)
                .serviceLevelObjectives(CONDITION_SLOS)
                .register(registry);
        sample.stop(timer);
    }
}
