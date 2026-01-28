package com.inventario.sistemaDeInventario.Inventory.DTO.Response;

import com.inventario.sistemaDeInventario.Inventory.Model.CategoryEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItemResponse {
    private Long id;
    private String name;
    private String description;
    private CategoryEnum category;
    private BigDecimal price;
    private int maxStackSize;

}
