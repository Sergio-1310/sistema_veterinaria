package com.example.huellitasVet.controller;

import com.example.huellitasVet.dto.Solicitudes;
import com.example.huellitasVet.dto.Vistas.Perfil;
import com.example.huellitasVet.dto.Vistas.SesionIniciada;
import com.example.huellitasVet.repository.UsuarioRepository;
import com.example.huellitasVet.security.JwtUtil;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager manager;
    private final UsuarioRepository usuarios;
    private final JwtUtil jwt;

    @PostMapping("/login")
    public SesionIniciada login(@Valid @RequestBody Solicitudes.Login datos) {
        try {
            var usuario = usuarios.findByEmail(datos.email().trim()).orElse(null);
            manager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            datos.email().trim(), datos.password()));
            if (usuario == null || !Boolean.TRUE.equals(usuario.getActivo()))
                throw new BadCredentialsException("Cuenta no disponible");
            return new SesionIniciada(jwt.emitir(usuario), Perfil.de(usuario));
        } catch (AuthenticationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
        }
    }

    @GetMapping("/me")
    public Perfil perfil(Authentication auth) {
        return usuarios.findByEmail(auth.getName())
                .filter(u -> Boolean.TRUE.equals(u.getActivo()))
                .map(Perfil::de)
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED, "Sesión no válida."));
    }
}
