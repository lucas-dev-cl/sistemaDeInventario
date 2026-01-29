package com.inventario.sistemaDeInventario.User.Controller;

import com.inventario.sistemaDeInventario.User.DTO.Request.RequestAdminUserDTO;
import com.inventario.sistemaDeInventario.User.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.User.DTO.Response.UserResponseDTO;
import com.inventario.sistemaDeInventario.User.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ROLE_ADMIN')")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService service;

    @PostMapping("/create")
    public ResponseEntity<MessageResponse> createUser(@RequestBody RequestAdminUserDTO dto){
        return ResponseEntity.ok(service.createUser(dto));
    }

    @DeleteMapping("/del/{userId}")
    public ResponseEntity<String> deleteUser(@PathVariable Long userId){
        service.deleteUser(userId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Usuario eliminado");
    }

    @GetMapping("/search")
    public ResponseEntity<Page<UserResponseDTO>> searchUser(@RequestParam String username, Pageable pageable){
        return ResponseEntity.ok(service.getUsers(username, pageable));
    }

}
