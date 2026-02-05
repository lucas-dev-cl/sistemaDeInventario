package com.inventario.sistemaDeInventario.Inventory.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "inventory_slot")
// Espacio dentro del inventario
public class InventorySlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY
    )
    @JoinColumn(name = "inventory_id")
    private Inventory inventory;

    private int slotIndex;

    @OneToOne(mappedBy = "slot", cascade = CascadeType.ALL)
    @Nullable
    private ItemStack itemStack;

}
