package com.example.huellitasVet.service;

import com.example.huellitasVet.dto.Solicitudes.Medico;
import com.example.huellitasVet.dto.Vistas.VeterinarioDto;
import com.example.huellitasVet.model.Veterinario;
import com.example.huellitasVet.repository.VeterinarioRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VeterinarioService {

    private final VeterinarioRepository veterinarioRepository;

    @Transactional(readOnly = true)
    public List<Veterinario> listarTodos() {
        return veterinarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Veterinario> buscar(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return listarTodos();
        }
        return veterinarioRepository.buscar(criterio.trim());
    }

    @Transactional(readOnly = true)
    public Veterinario buscarPorId(Long id) {
        return veterinarioRepository
                .findById(id)
                .orElseThrow(() -> ErroresDeNegocio.ausente("Veterinario"));
    }

    @Transactional
    public Veterinario guardar(Veterinario veterinario) {
        if (veterinario.getActivo() == null) {
            veterinario.setActivo(true);
        }
        return veterinarioRepository.save(veterinario);
    }

    @Transactional
    public VeterinarioDto guardar(Long id, Medico datos) {
        var v = id == null ? new Veterinario() : buscarPorId(id);
        v.setNombres(datos.nombres().trim());
        v.setApellidos(datos.apellidos().trim());
        v.setCorreo(datos.correo().trim());
        v.setTelefono(datos.telefono());
        v.setEspecialidad(datos.especialidad());
        return VeterinarioDto.de(guardar(v));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public VeterinarioDto activar(Long id, boolean activo) {
        var v = buscarPorId(id);
        v.setActivo(activo);
        return VeterinarioDto.de(v);
    }
}
