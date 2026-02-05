package com.inventario.sistemaDeInventario.Config.Security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

// El AuthenticationEntryPoint se ejecuta antes de que el request llegue al controlador
@Component
public class CustomAuthEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {

        // Establecemos status que va a devolver
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        // Tipo de contenido, JSON
        response.setContentType("application/json");

        // Respuesta escrita
        response.getWriter().write("""
            { "error": "Credenciales inválidas" }
        """);
    }
}
