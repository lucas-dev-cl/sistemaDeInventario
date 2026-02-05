package com.inventario.sistemaDeInventario.Plan.Service;

import com.inventario.sistemaDeInventario.Exception.PlanNotFoundException;
import com.inventario.sistemaDeInventario.Exception.UserNotFoundException;
import com.inventario.sistemaDeInventario.Plan.DTO.Request.PlanStatusDTO;
import com.inventario.sistemaDeInventario.Plan.DTO.Request.UpdatePlanDTO;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanResponse;
import com.inventario.sistemaDeInventario.Plan.Model.PlanEntity;
import com.inventario.sistemaDeInventario.Plan.Repository.PlanRepository;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import com.inventario.sistemaDeInventario.User.Repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanAdminService {

    private final PlanRepository planRepository;
    private final UserRepository userRepository;

    /**
     * ADMIN: Actualizar un plan existente
     */
    @Transactional
    public PlanResponse updatePlan(Long planId, UpdatePlanDTO dto) {
        PlanEntity plan = planRepository.findById(planId)
                .orElseThrow(() -> new PlanNotFoundException("Plan no encontrado"));

        plan.setName(dto.getName());
        plan.setMaxInventories(dto.getMaxInventories());
        plan.setPrice(dto.getPrice());

        planRepository.save(plan);

        return mapToDTO(plan);
    }

    /**
     * ADMIN: Activar/desactivar un plan
     */
    @Transactional
    public void togglePlanStatus(Long planId, PlanStatusDTO dto) {
        PlanEntity plan = planRepository.findById(planId)
                .orElseThrow(() -> new PlanNotFoundException("Plan no encontrado"));

        plan.setActive(dto.getActive());
        planRepository.save(plan);
    }

    /**
     * ADMIN: Ver todos los planes (activos e inactivos)
     */
    public List<PlanResponse> getAllPlans() {
        return planRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * ADMIN: Asignar plan a un usuario (manualmente)
     */
    @Transactional
    public void assignPlanToUser(Long userId, Long planId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("usuario", "id", userId));

        PlanEntity plan = planRepository.findById(planId)
                .orElseThrow(() -> new PlanNotFoundException("Plan no encontrado"));

        user.setPlan(plan);
        userRepository.save(user);
    }

    private PlanResponse mapToDTO(PlanEntity plan) {
        int totalUsers = planRepository.countUsersByPlanId(plan.getId());

        return PlanResponse.builder()
                .id(plan.getId())
                .name(plan.getName())
                .maxInventories(plan.getMaxInventories())
                .price(plan.getPrice())
                .active(plan.getActive())
                .totalUsers(totalUsers)
                .build();
    }
}
