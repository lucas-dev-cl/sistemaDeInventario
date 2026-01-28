package com.inventario.sistemaDeInventario.Config.Security.Jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // Verificamos si el header tiene Authorization y si coincide con los de jwt que empiezan con bearer
        // Sino entonces seguimos sin autenticar
        String authHeader = request.getHeader("Authorization");

        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            filterChain.doFilter(request, response);
            return; // Seguimos sin autenticar
        }

        // Obtenemos el token del header
        String jwt = authHeader.substring(7);
        // Extraemos el username del token
        String username = jwtService.extractUsername(jwt);

        // Si tenemos un usuario pero no tiene autenticacion entonces...
        if(username != null && SecurityContextHolder.getContext().getAuthentication() == null){
            // Cargamos al usuario
            UserDetails user = userDetailsService.loadUserByUsername(username);

            // Verificamos que el token siga siendo valido
            if(jwtService.isTokenValid(jwt, user)){
                // Creamos la autenticacion
                Authentication auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

                // Seteamos la autenticacion al contexto
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        // Terminamos con este filtrado, seguimos con los demas
        filterChain.doFilter(request, response);
    }
}
