package com.inventario.sistemaDeInventario.Plan.Model;

import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;


@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "plan")
public class PlanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // BASIC, PRO, ENTERPRISE

    @Column(nullable = false)
    private int maxInventories;

    private BigDecimal price;

    private Boolean active;

    @OneToMany(mappedBy = "plan")
    private List<UserEntity> users;

}
