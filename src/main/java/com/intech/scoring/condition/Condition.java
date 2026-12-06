package com.intech.scoring.condition;

import com.intech.scoring.dto.ConditionResult;
import com.intech.scoring.dto.Customer;

import java.util.Map;

public interface Condition {
    String getId();
    String getName();
    int getPriority();
    boolean isRequired();
    ConditionResult evaluate(Customer customer);
    Map<String, Object> getConfiguration();
}
