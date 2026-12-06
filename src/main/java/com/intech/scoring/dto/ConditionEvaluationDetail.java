package com.intech.scoring.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class ConditionEvaluationDetail {

    private String conditionName;

    private boolean required;

    private Map<String, Object> config = new HashMap<>();

    private ConditionResult result;
}
