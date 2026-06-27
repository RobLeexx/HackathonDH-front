package com.valencia.dataspaces.adapters.outbound.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoutePlanJpaRepository extends JpaRepository<RoutePlanEntity, String> {
    List<RoutePlanEntity> findByScenarioType(String scenarioType);
}
