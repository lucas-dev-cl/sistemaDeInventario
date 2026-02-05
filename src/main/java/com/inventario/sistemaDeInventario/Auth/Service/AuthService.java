package com.inventario.sistemaDeInventario.Auth.Service;

import com.inventario.sistemaDeInventario.Auth.DTO.Request.LoginRequestDTO;
import com.inventario.sistemaDeInventario.Auth.DTO.Request.RegisterRequestDTO;
import com.inventario.sistemaDeInventario.Auth.DTO.Response.LoginResponse;
import com.inventario.sistemaDeInventario.Auth.DTO.Response.RegisterResponse;
import com.inventario.sistemaDeInventario.Config.Security.Jwt.JwtService;
import com.inventario.sistemaDeInventario.Config.Security.User.UserDetailsImpl;
import com.inventario.sistemaDeInventario.Exception.PasswordsDoNotMatchException;
import com.inventario.sistemaDeInventario.Exception.RoleNotFoundException;
import com.inventario.sistemaDeInventario.Exception.UserAlreadyExistsException;
import com.inventario.sistemaDeInventario.Exception.UserNotFoundException;
import com.inventario.sistemaDeInventario.User.Model.RoleEntity;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import com.inventario.sistemaDeInventario.User.Repository.RoleRepository;
import com.inventario.sistemaDeInventario.User.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    // Funcion para registrar usuario
    public RegisterResponse registerUser(RegisterRequestDTO dto){
        // Verificamos si el nombre de usuario ya existe
        if(userRepository.existsByUsername(dto.getUsername())){
            throw new UserAlreadyExistsException(dto.getUsername());
        }

        // Verificamos que la contraseña coincida con la confirmacion
        if(!dto.getPassword().equals(dto.getConfirmPassword())){
            throw new PasswordsDoNotMatchException("La contraseña ingresada no coincide con la confirmacion de la contraseña");
        }

        RoleEntity role = roleRepository.findByRoleName("ROLE_USER")
                .orElseThrow(() -> new RoleNotFoundException("ROLE_USER"));

        // Le asignamos los valores al usuario
        UserEntity user = new UserEntity();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(List.of(role));
        user.setEnabled(true);

        // Guardamos
        UserEntity userSaved = userRepository.save(user);

        return new RegisterResponse("El usuario " + userSaved.getUsername() + " ha sido registrado");
    }

    public LoginResponse loginUser(LoginRequestDTO dto){
        // Autenticamos con authenticationManager, usa el loadByUsername y demas para comparar
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
        );

        // GetPrincipal es el usuario autenticado, pero devuelve Object, por eso el cast
        UserDetails userDetails = (UserDetails) auth.getPrincipal();

        // Generamos el token del usuario
        String token = jwtService.generateToken(userDetails);

        // Roles del usuario
        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return new LoginResponse(token, userDetails.getUsername(), roles);
    }

    /**
     * Obtiene el usuario autenticado desde la base de datos
     * a partir del username contenido en UserDetails.
     *
     * @param userDetails Usuario autenticado.
     * @return UserEntity correspondiente.
     */
    public UserEntity getAuthenticatedUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "usuario",
                                "nombre",
                                userDetails.getUsername()
                        )
                );
    }

    /**
     * Obtiene directamente el ID del usuario autenticado
     * cuando se usa un UserDetails custom.
     */
    public Long getAuthenticatedUserId(UserDetails userDetails) {
        return ((UserDetailsImpl) userDetails).getId();
    }
}
