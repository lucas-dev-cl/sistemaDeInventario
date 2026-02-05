package com.inventario.sistemaDeInventario.Plan.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyPlanResponse {
    private String planName;                // "PREMIUM"
    private Integer maxInventories;         // 50
    private Integer currentInventories;     // 12
    private Integer remainingInventories;   // 38
    private BigDecimal price;               // 20000.00
    private String message;                 // "Contactá al admin" o null

    // Factory method para usuarios sin plan
    public static MyPlanResponse noplan() {
        return MyPlanResponse.builder()
                .planName("Sin plan")
                .maxInventories(0)
                .currentInventories(0)
                .remainingInventories(0)
                .price(BigDecimal.ZERO)
                .message("No tenés un plan activo. Contactá al administrador para activar tu cuenta.")
                .build();
    }
}