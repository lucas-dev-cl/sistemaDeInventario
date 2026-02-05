package com.inventario.sistemaDeInventario.Plan.DTO.Request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePlanDTO {
    private String name;
    private int maxInventories;
    private BigDecimal price;
}
