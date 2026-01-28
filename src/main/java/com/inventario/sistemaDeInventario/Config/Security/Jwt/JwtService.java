package com.inventario.sistemaDeInventario.Config.Security.Jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@RequiredArgsConstructor
@Service
public class JwtService {

    private final JwtProperties jwtProperties;

    // Metodo para crear el token
    public String generateToken(UserDetails userDetails){
        return Jwts.builder()
                .setSubject(userDetails.getUsername()) // A quien pertenece
                .claim("roles", userDetails // El contenido van a ser los roles, pasados a String
                        .getAuthorities()
                        .stream()
                        .map(grantedAuthority -> grantedAuthority.getAuthority())
                        .toList())
                .setIssuedAt(new Date()) // Cuando se emitio
                .setExpiration(new Date(System.currentTimeMillis() + jwtProperties.getExpiration())) // Cuando expira
                .signWith(getKey()) // Llave y firma
                .compact();
    }

    // Creamos la clave del jwt
    private Key getKey(){
        return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    // Funcion para extraer todos los claims
    private Claims extractAllClaims(String token){
        return Jwts.parserBuilder() // Leector de tokens
                .setSigningKey(getKey()) // Le asignamos la clave que deberia de usar y deberia de tener el token
                .build() // armamos el lector
                .parseClaimsJws(token) // Lee y valida el token
                .getBody(); // Devolvemos el payload
    }

    public String extractUsername(String token){
        return extractAllClaims(token).getSubject();
    }

    public Date extractExpiration(String token){
        return extractAllClaims(token).getExpiration();
    }

    private boolean isTokenExpired(String token){
        return extractExpiration(token).before(new Date());
    }

    public boolean isTokenValid(String token, UserDetails userDetails){
        try{
            String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        }
        catch (JwtException | IllegalArgumentException e){
            return false;
        }
    }
}
