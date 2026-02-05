package com.inventario.sistemaDeInventario.Plan.Controller;

import com.inventario.sistemaDeInventario.Plan.DTO.Response.MyPlanResponse;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanChangeRequestResponse;
import com.inventario.sistemaDeInventario.Plan.DTO.Response.PlanPublicResponse;
import com.inventario.sistemaDeInventario.Plan.Service.PlanUserService;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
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
public class UserPlanController {

    private final PlanUserService service;

    @GetMapping("/available")
    public ResponseEntity<List<PlanPublicResponse>> myPlan(){
        return ResponseEntity.ok(service.getAvailablePlans());
    }

    @GetMapping("/my-plan")
    public ResponseEntity<MyPlanResponse> myPlan(@AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.ok(service.getMyPlan(userDetails));
    }

    @PostMapping("/request-change/{planName}")
    public ResponseEntity<PlanChangeRequestResponse> requestPlanChange( @AuthenticationPrincipal UserDetails userDetails, @PathVariable String planName){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.requestPlanChange(userDetails, planName));
    }

}
