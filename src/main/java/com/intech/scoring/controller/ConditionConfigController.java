package com.intech.scoring.controller;

import com.intech.scoring.entity.ConditionConfigEntity;
import com.intech.scoring.service.ConditionConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/condition-configs")
@Tag(name = "Condition Configs", description = "Runtime configuration of scoring conditions")
public class ConditionConfigController {

    private final ConditionConfigService configService;

    public ConditionConfigController(ConditionConfigService configService) {
        this.configService = configService;
    }

    @PutMapping("/{type}/enable")
    @Operation(summary = "Enable or disable a condition by type")
    public ResponseEntity<?> setConditionEnabled(@PathVariable String type,
                                                 @RequestParam boolean enabled) {
        ConditionConfigEntity updated = configService.setConditionEnabled(type, enabled);

        if (updated == null) {
            return ResponseEntity.status(404)
                    .body("Condition with type '" + type + "' not found.");
        }

        return ResponseEntity.ok(Map.of(
                "type", updated.getType(),
                "enabled", updated.isEnabled()));
    }
}
