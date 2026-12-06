package com.intech.scoring.condition;

import com.intech.scoring.entity.ConditionConfigEntity;
import com.intech.scoring.repository.ConditionConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ConditionFactory {

    private static final Logger log = LoggerFactory.getLogger(ConditionFactory.class);

    private final ConditionConfigRepository configRepository;

    public ConditionFactory(ConditionConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    public List<Condition> createFromDatabase() {
        List<ConditionConfigEntity> enabledConfigs = configRepository.findByEnabledTrue();
        log.info("Loading {} conditions from database", enabledConfigs.size());

        List<Condition> conditions = new ArrayList<>();
        for (ConditionConfigEntity config : enabledConfigs) {
            try {
                Condition condition = createCondition(config.getType(), config.getParameters());
                conditions.add(condition);
                log.info("Created condition from DB: {} (priority {})",
                        condition.getId(), condition.getPriority());
            } catch (Exception ex) {
                log.error("Error creating condition {}: {}", config.getType(), ex.getMessage(), ex);
            }
        }
        return conditions;
    }

    public Condition createCondition(String type, Map<String, String> parameters) {
        return switch (type) {
            case "SalaryThreshold" -> new SalaryThresholdCondition(
                    decimalParam(parameters, "MinimumSalary", new BigDecimal("3000")),
                    decimalParam(parameters, "SalaryMultiplier", new BigDecimal("3.0")));
            case "LoanCountLimit" -> new LoanCountLimitCondition(
                    intParam(parameters, "MaxLoanCount", 3));
            case "AccountBalance" -> new AccountBalanceCondition(
                    decimalParam(parameters, "MinimumBalance", new BigDecimal("1000")),
                    decimalParam(parameters, "BalanceMultiplier", new BigDecimal("2.0")));
            case "DefaultHistory" -> new HasDefaultHistoryCondition(
                    boolParam(parameters, "FailIfHasDefault", true));
            default -> throw new IllegalArgumentException("Unknown condition type: " + type);
        };
    }

    private static BigDecimal decimalParam(Map<String, String> parameters, String name, BigDecimal defaultValue) {
        if (parameters != null && parameters.containsKey(name)) {
            try {
                return new BigDecimal(parameters.get(name));
            } catch (NumberFormatException ignored) {
            }
        }
        return defaultValue;
    }

    private static int intParam(Map<String, String> parameters, String name, int defaultValue) {
        if (parameters != null && parameters.containsKey(name)) {
            try {
                return Integer.parseInt(parameters.get(name));
            } catch (NumberFormatException ignored) {
            }
        }
        return defaultValue;
    }

    private static boolean boolParam(Map<String, String> parameters, String name, boolean defaultValue) {
        if (parameters != null && parameters.containsKey(name)) {
            return Boolean.parseBoolean(parameters.get(name));
        }
        return defaultValue;
    }
}
