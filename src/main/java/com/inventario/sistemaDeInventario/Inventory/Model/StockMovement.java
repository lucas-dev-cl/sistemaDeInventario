package com.inventario.sistemaDeInventario.Inventory.Model;

import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "stock_movements")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "stack_id", nullable = false)
    private ItemStack itemStack;

    @Column(nullable = false)
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovementType type;  // SALE, PURCHASE, ADJUSTMENT, WASTE, etc.

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovementDirection direction;  // IN, OUT

    private String description;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    // Opcional: usuario que hizo el movimiento
    @ManyToOne
    private UserEntity user;
}
