package com.inventario.sistemaDeInventario.User.Model;

import com.inventario.sistemaDeInventario.Inventory.Model.Inventory;
import com.inventario.sistemaDeInventario.Inventory.Model.Item;
import com.inventario.sistemaDeInventario.Plan.Model.PlanEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String username;
    private String password;
    private boolean enabled = true;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    private List<Inventory> userInventories = new ArrayList<>();

    // Configuracion
    @ManyToMany(
            fetch = FetchType.LAZY
    )
    @JoinTable(
            name = "user_role",
            joinColumns = @JoinColumn(name = "userId"),
            inverseJoinColumns = @JoinColumn(name = "roleId")
    )
    private List<RoleEntity> roles = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Item> items = new ArrayList<>();

    // Necesitamos saber que plan tiene este usuario
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private PlanEntity plan;

    public UserEntity(String username, String password){
        this.username = username;
        this.password = password;
    }
}
