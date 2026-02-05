package com.inventario.sistemaDeInventario.Plan.Repository;

import com.inventario.sistemaDeInventario.Plan.Model.PlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<PlanEntity, Long> {
    Optional<PlanEntity> findByName(String name);
    List<PlanEntity> findByActiveTrue();
    int countUsersByPlanId(Long planId);
    Optional<PlanEntity> findByNameAndActiveTrue(String name);
}
