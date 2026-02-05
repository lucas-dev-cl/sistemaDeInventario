package com.inventario.sistemaDeInventario.Plan.DTO.Response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PlanResponse {
    private Long id;
    private String name;
    private Integer maxInventories;
    private BigDecimal price;
    private Boolean active;
    private int totalUsers;
}