package com.intech.scoring.repository;

import com.intech.scoring.entity.ScoringResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScoringResultRepository extends JpaRepository<ScoringResultEntity, Long> {
}
