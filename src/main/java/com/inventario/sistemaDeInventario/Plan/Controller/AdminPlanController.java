package com.inventario.sistemaDeInventario.Plan.Controller;

import com.inventario.sistemaDeInventario.Plan.DTO.Request.PlanStatusDTO;
import com.inventario.sistemaDeInventario.Plan.DTO.Request.UpdatePlanDTO;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanResponse;
import com.inventario.sistemaDeInventario.Plan.Service.PlanAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/plan")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin - Plan", description = "Operaciones administrativas de los planes")
public class AdminPlanController {

    private final PlanAdminService service;

    @Operation(
            summary = "Actualizar plan",
            description = "Actualizamos el plan por id"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Plan actulizado correctamente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Plan no encontrado")
    })
    @PatchMapping("/update/{planId}")
    public ResponseEntity<PlanResponse> update(
            @Parameter(
                    description = "ID del plan a actualizar",
                    example = "3",
                    required = true
            )
            @PathVariable Long planId,
            @Valid @RequestBody UpdatePlanDTO dto){
        return ResponseEntity.ok(service.updatePlan(planId, dto));
    }

    @Operation(
            summary = "Estado del plan",
            description = "Operacion para cambiar el estado del plan"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Estado del plan cambiado correctamente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Plan no encontrado")
    })
    @PatchMapping("/{planId}/status")
    public ResponseEntity<Void> toggleActive(
            @Parameter(
                    description = "ID del plan cuyo estado se desea cambiar",
                    example = "5",
                    required = true
            )
            @PathVariable Long planId,
            @Valid @RequestBody PlanStatusDTO dto){
        service.togglePlanStatus(planId, dto);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Obtener planes",
            description = "Obtenemos todos los planes"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Obtencion de planes exitosa"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @GetMapping("/")
    public ResponseEntity<List<PlanResponse>> getPlans(){
        return ResponseEntity.ok(service.getAllPlans());
    }

    @Operation(
            summary = "Asignar plan",
            description = "Asignamos plan a un usuario por id"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Plan asignado correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "409", description = "El usuario ya tiene este plan activo")
    })
    @PatchMapping("/assign/{userId}/{planId}")
    public ResponseEntity<Void> assignPlan(
            @Parameter(
                    description = "ID del usuario al que se le asignará el plan",
                    example = "10",
                    required = true
            )
            @PathVariable Long userId,

            @Parameter(
                    description = "ID del plan que se asignará al usuario",
                    example = "2",
                    required = true
            )
            @PathVariable Long planId){
        service.assignPlanToUser(userId, planId);
        return ResponseEntity.noContent().build();
    }
}