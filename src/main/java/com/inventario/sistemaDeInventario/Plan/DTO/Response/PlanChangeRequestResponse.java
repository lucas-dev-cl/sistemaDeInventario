package com.inventario.sistemaDeInventario.Plan.DTO.Response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class PlanChangeRequestResponse {
    private String message;
    private String currentPlan;
    private String requestedPlan;
    private BigDecimal requestedPrice;
}
