package com.intech.scoring.service;

import com.intech.scoring.entity.ConditionConfigEntity;
import com.intech.scoring.repository.ConditionConfigRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConditionConfigService {

    private final ConditionConfigRepository configRepository;

    public ConditionConfigService(ConditionConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    @Transactional
    public ConditionConfigEntity setConditionEnabled(String type, boolean enabled) {
        return configRepository.findByType(type)
                .map(config -> {
                    config.setEnabled(enabled);
                    return configRepository.save(config);
                })
                .orElse(null);
    }
}
