package com.inventario.sistemaDeInventario.DataLoader;

import com.inventario.sistemaDeInventario.Plan.Model.PlanEntity;
import com.inventario.sistemaDeInventario.Plan.Repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@RequiredArgsConstructor
@Component
@Profile("!test")
public class PlanLoader implements CommandLineRunner {

    private final PlanRepository planRepository;

    @Override
    public void run(String... args) throws Exception {
        createOrUpdatePlan("BASIC", 1, new BigDecimal("2000.00"), true);
    }

    private void createOrUpdatePlan(
            String name,
            int maxInventories,
            BigDecimal price,
            boolean active
    ) {
        PlanEntity plan = planRepository.findByName(name)
                .orElseGet(() -> new PlanEntity());

        plan.setName(name);
        plan.setMaxInventories(maxInventories);
        plan.setPrice(price);
        plan.setActive(active);

        planRepository.save(plan);
    }
}
