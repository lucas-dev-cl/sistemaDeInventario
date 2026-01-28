package com.inventario.sistemaDeInventario.Inventory.Model;

import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Contenedor logico del inventario
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "inventory",
        uniqueConstraints =
                @UniqueConstraint(columnNames = {"owner_id", "name"}) // No puede haber un mismo id con el mismo nombre 2 veces
)
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    @ManyToOne(
            fetch = FetchType.LAZY
    )
    @JoinColumn(name = "owner_id")
    private UserEntity owner;
    private int maxSlots;
    private LocalDateTime localDateTime = LocalDateTime.now();

    @OneToMany(mappedBy = "inventory", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InventorySlot> slots = new ArrayList<>();
}
