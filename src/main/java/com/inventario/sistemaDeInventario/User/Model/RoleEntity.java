package com.inventario.sistemaDeInventario.User.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "roles")
public class RoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String roleName;

    // Ya mapeado en UserEntity, no creamos tabla y simplemente usamos la intermediaria que creo el dueño
    @ManyToMany(mappedBy = "roles")
    private List<UserEntity> user;

    public RoleEntity(String roleName){
        this.roleName = roleName;
    }
}
