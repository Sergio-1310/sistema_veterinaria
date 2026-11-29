package com.example.huellitasVet.service;

import com.example.huellitasVet.dto.Solicitudes.Persona;
import com.example.huellitasVet.dto.Vistas.PropietarioDto;
import com.example.huellitasVet.model.Propietario;
import com.example.huellitasVet.repository.PropietarioRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PropietarioService {

    private final PropietarioRepository propietarioRepository;

    @Transactional(readOnly = true)
    public List<Propietario> obtenerTodos() {
        return propietarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Propietario> obtenerPorId(Long id) {
        return propietarioRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Propietario> buscar(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return obtenerTodos();
        }
        return propietarioRepository
                .findByNombresContainingIgnoreCaseOrApellidosContainingIgnoreCaseOrCorreoContainingIgnoreCase(
                        criterio, criterio, criterio);
    }

    @Transactional
    public Propietario guardar(Propietario propietario) {
        if (propietario.getId() == null
                && propietarioRepository.existsByCorreo(propietario.getCorreo())) {
            throw ErroresDeNegocio.conflicto("Ya existe un propietario registrado con ese correo.");
        }
        return propietarioRepository.save(propietario);
    }

    @Transactional
    public void eliminar(Long id) {
        var propietario =
                propietarioRepository
                        .findById(id)
                        .orElseThrow(() -> ErroresDeNegocio.ausente("Propietario"));
        if (org.hibernate.Hibernate.size(propietario.getMascotas()) > 0) {
            throw ErroresDeNegocio.conflicto("El propietario tiene mascotas asociadas.");
        }
        propietarioRepository.delete(propietario);
    }

    @Transactional
    public PropietarioDto guardar(Long id, Persona datos) {
        var p =
                id == null
                        ? new Propietario()
                        : obtenerPorId(id)
                                .orElseThrow(() -> ErroresDeNegocio.ausente("Propietario"));
        p.setNombres(datos.nombres().trim());
        p.setApellidos(datos.apellidos().trim());
        p.setTelefono(datos.telefono().trim());
        p.setCorreo(datos.correo().trim());
        return PropietarioDto.de(guardar(p));
    }
}
