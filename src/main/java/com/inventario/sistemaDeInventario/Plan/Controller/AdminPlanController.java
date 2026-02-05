package com.inventario.sistemaDeInventario.Plan.Controller;

import com.inventario.sistemaDeInventario.Plan.DTO.Request.PlanStatusDTO;
import com.inventario.sistemaDeInventario.Plan.DTO.Request.UpdatePlanDTO;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanResponse;
import com.inventario.sistemaDeInventario.Plan.Service.PlanAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/plan")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminPlanController {

    private final PlanAdminService service;

    @PatchMapping("/update/{planId}")
    public ResponseEntity<PlanResponse> update(@PathVariable Long planId, @RequestBody UpdatePlanDTO dto){
        return ResponseEntity.ok(service.updatePlan(planId, dto));
    }

    @PatchMapping("/{planId}/status")
    public ResponseEntity<Void> toggleActive(@PathVariable Long planId, @RequestBody PlanStatusDTO dto){
        service.togglePlanStatus(planId, dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/")
    public ResponseEntity<List<PlanResponse>> getPlans(){
        return ResponseEntity.ok(service.getAllPlans());
    }

    @PatchMapping("/assign/{userId}/{planId}")
    public ResponseEntity<Void> assignPlan(@PathVariable Long userId, @PathVariable Long planId){
        service.assignPlanToUser(userId, planId);
        return ResponseEntity.noContent().build();
    }

}
