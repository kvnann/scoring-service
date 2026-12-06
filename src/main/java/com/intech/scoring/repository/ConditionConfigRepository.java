package com.intech.scoring.repository;

import com.intech.scoring.entity.ConditionConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConditionConfigRepository extends JpaRepository<ConditionConfigEntity, Long> {

    List<ConditionConfigEntity> findByEnabledTrue();

    Optional<ConditionConfigEntity> findByType(String type);
}
