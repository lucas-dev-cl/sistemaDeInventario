package com.inventario.sistemaDeInventario.Auth.Controller;

import com.inventario.sistemaDeInventario.Auth.DTO.Request.LoginRequestDTO;
import com.inventario.sistemaDeInventario.Auth.DTO.Request.RegisterRequestDTO;
import com.inventario.sistemaDeInventario.Auth.DTO.Response.LoginResponse;
import com.inventario.sistemaDeInventario.Auth.DTO.Response.RegisterResponse;
import com.inventario.sistemaDeInventario.Auth.Service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> registerUser(@Valid @RequestBody RegisterRequestDTO dto) {
        return ResponseEntity.ok(service.registerUser(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequestDTO dto) {
        return ResponseEntity.ok(service.loginUser(dto));
    }

}
