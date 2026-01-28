package com.inventario.sistemaDeInventario.Inventory.Model;

import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Producto
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(
        name = "item",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "name"})
)
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    @Enumerated(EnumType.STRING)
    private CategoryEnum category;
    private BigDecimal price;
    private boolean Stackeable;
    private int maxStackSize;

    @OneToMany(mappedBy = "item")
    private List<ItemStack> itemStack = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

}
