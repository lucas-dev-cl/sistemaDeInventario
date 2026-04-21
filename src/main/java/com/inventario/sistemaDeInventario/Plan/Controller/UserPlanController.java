package com.inventario.sistemaDeInventario.Plan.Controller;

import com.inventario.sistemaDeInventario.Plan.DTO.Response.MyPlanResponse;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanChangeRequestResponse;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanPublicResponse;
import com.inventario.sistemaDeInventario.Plan.Service.PlanUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/plan")
@PreAuthorize("hasAnyRole('USER','ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Usuario - Plan", description = "Operaciones para el plan del usuario")
public class UserPlanController {

    private final PlanUserService service;


    @Operation(
            summary = "Planes disponibles",
            description = "Obtenemos los planes disponibles para el usuario"
    )
    @ApiResponse(responseCode = "200", description = "Mostramos planes disponibles")
    @GetMapping("/available")
    public ResponseEntity<List<PlanPublicResponse>> myPlan(){
        return ResponseEntity.ok(service.getAvailablePlans());
    }

    @Operation(
            summary = "Plan del usuario",
            description = "Obtenemos el plan actual del usuario"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mostramos el plan del usuario"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/my-plan")
    public ResponseEntity<MyPlanResponse> myPlan(@AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.ok(service.getMyPlan(userDetails));
    }

    @Operation(
            summary = "Solicitar cambio de plan",
            description = "El usuario solicita cambiar de plan"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Solicitud de cambio de plan generada correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "404", description = "El plan solicitado no existe"),
            @ApiResponse(responseCode = "409", description = "El usuario ya posee el plan solicitado")
    })
    @PostMapping("/request-change/{planName}")
    public ResponseEntity<PlanChangeRequestResponse> requestPlanChange( @AuthenticationPrincipal UserDetails userDetails, @PathVariable String planName){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.requestPlanChange(userDetails, planName));
    }
}
