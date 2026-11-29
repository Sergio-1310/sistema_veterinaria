package com.example.huellitasVet.service;

import static com.example.huellitasVet.service.ErroresDeNegocio.*;

import com.example.huellitasVet.dto.Solicitudes.*;
import com.example.huellitasVet.dto.Vistas.Perfil;
import com.example.huellitasVet.model.Usuario;
import com.example.huellitasVet.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public List<Perfil> listar() {
        return usuarios.findAll().stream().map(Perfil::de).toList();
    }

    public Perfil detalle(Long id) {
        return Perfil.de(buscar(id));
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> ausente("Usuario"));
    }

    private void actualizar(Usuario u, Cuenta datos) {
        u.setNombre(datos.nombre().trim());
        u.setEmail(datos.email().trim());
        u.setRol(datos.rol());
    }

    private void clave(Usuario u, String valor) {
        if (valor == null
                || valor.isBlank()
                || valor.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña es obligatoria y admite hasta 72 bytes.");
        u.setPassword(encoder.encode(valor));
    }

    public Perfil crear(Cuenta datos) {
        var u = new Usuario();
        actualizar(u, datos);
        clave(u, datos.password());
        return Perfil.de(usuarios.save(u));
    }

    public Perfil editar(Long id, Cuenta datos, String actor) {
        var u = buscar(id);
        if (u.getEmail().equals(actor) && !"ADMIN".equals(datos.rol()))
            throw conflicto("No puedes retirar tu propio rol de administrador.");
        actualizar(u, datos);
        return Perfil.de(u);
    }

    public Perfil activar(Long id, Activacion datos, String actor) {
        var u = buscar(id);
        if (u.getEmail().equals(actor) && !datos.activo())
            throw conflicto("No puedes desactivar tu propia cuenta.");
        u.setActivo(datos.activo());
        return Perfil.de(u);
    }

    public void cambiarClave(Long id, Clave datos) {
        clave(buscar(id), datos.password());
    }
}
