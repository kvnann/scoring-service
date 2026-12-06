package com.intech.scoring.config;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
public class ConditionProperties {

    // Must match a case in ConditionFactory.
    private String type;

    private boolean enabled = true;

    // A failing required condition rejects the customer.
    private boolean required;

    // Lower numbers are evaluated first.
    private int priority;

    private Map<String, String> parameters = new LinkedHashMap<>();
}
