package com.example.huellitasVet.restController;

import com.example.huellitasVet.dto.Solicitudes.*;
import com.example.huellitasVet.dto.Vistas.Perfil;
import com.example.huellitasVet.service.UsuarioService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuariosController {
    private final UsuarioService usuarios;

    @GetMapping
    public List<Perfil> listar() {
        return usuarios.listar();
    }

    @GetMapping("/{id}")
    public Perfil detalle(@PathVariable Long id) {
        return usuarios.detalle(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Perfil crear(@Valid @RequestBody Cuenta datos) {
        return usuarios.crear(datos);
    }

    @PutMapping("/{id}")
    public Perfil editar(@PathVariable Long id, @Valid @RequestBody Cuenta datos, Principal actor) {
        return usuarios.editar(id, datos, actor.getName());
    }

    @PatchMapping("/{id}/activo")
    public Perfil activar(
            @PathVariable Long id, @Valid @RequestBody Activacion datos, Principal actor) {
        return usuarios.activar(id, datos, actor.getName());
    }

    @PutMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarClave(@PathVariable Long id, @Valid @RequestBody Clave datos) {
        usuarios.cambiarClave(id, datos);
    }
}
