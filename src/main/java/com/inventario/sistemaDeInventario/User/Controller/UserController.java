package com.inventario.sistemaDeInventario.User.Controller;

import com.inventario.sistemaDeInventario.User.DTO.Request.UpdateUserDTO;
import com.inventario.sistemaDeInventario.User.DTO.Response.UpdateUserResponse;
import com.inventario.sistemaDeInventario.User.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@PreAuthorize("hasAnyRole('USER','ADMIN')")
@RequiredArgsConstructor
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService service;

    @PatchMapping("/editProfile")
    public ResponseEntity<UpdateUserResponse> editUserProfile(@RequestBody UpdateUserDTO dto, @AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.ok(service.updateMyProfile(dto, userDetails));
    }
}
