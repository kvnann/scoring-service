package com.intech.scoring.service;

import com.intech.scoring.config.ConditionProperties;
import com.intech.scoring.config.ConditionsProperties;
import com.intech.scoring.entity.ConditionConfigEntity;
import com.intech.scoring.repository.ConditionConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final ConditionConfigRepository configRepository;
    private final ConditionsProperties conditionsProperties;

    public DataSeeder(ConditionConfigRepository configRepository,
                      ConditionsProperties conditionsProperties) {
        this.configRepository = configRepository;
        this.conditionsProperties = conditionsProperties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (configRepository.count() > 0) {
            log.info("Condition configs already present; skipping seed");
            return;
        }

        List<ConditionConfigEntity> entities = new ArrayList<>();
        for (ConditionProperties props : conditionsProperties.getConditions()) {
            ConditionConfigEntity entity = new ConditionConfigEntity();
            entity.setType(props.getType());
            entity.setEnabled(props.isEnabled());
            entity.setRequired(props.isRequired());
            entity.setPriority(props.getPriority());
            entity.setParameters(props.getParameters());
            entities.add(entity);
        }

        configRepository.saveAll(entities);
        log.info("Seeded {} condition configs", entities.size());
    }
}
