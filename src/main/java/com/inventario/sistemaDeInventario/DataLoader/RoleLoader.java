package com.inventario.sistemaDeInventario.DataLoader;

import com.inventario.sistemaDeInventario.User.Model.RoleEntity;
import com.inventario.sistemaDeInventario.User.Repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("!test")
public class RoleLoader implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        createRole("ROLE_USER");
        createRole("ROLE_ADMIN");
    }

    public void createRole(String roleName){
        roleRepository.findByRoleName(roleName)
                .orElseGet(() -> roleRepository.save(new RoleEntity(roleName)));
    }
}
