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
public class PlanPublicResponse {
    private String name;                    // "BASIC", "PREMIUM", "ENTERPRISE"
    private Integer maxInventories;         // 10, 50, -1 (ilimitado)
    private BigDecimal price;               // 10000.00 (en ARS o USD)
    private String description;             // "Ideal para pequeños negocios"
    private List<String> features;          // ["10 inventarios", "Soporte por email"]
    private boolean recommended;            // true/false (para destacar en UI)
}