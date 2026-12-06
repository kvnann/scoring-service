package com.intech.scoring.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Data
@ConfigurationProperties(prefix = "scoring-service")
public class ConditionsProperties {

    private List<ConditionProperties> conditions = new ArrayList<>();
}
