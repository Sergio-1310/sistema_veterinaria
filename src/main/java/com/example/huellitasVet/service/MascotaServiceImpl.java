package com.example.huellitasVet.service;

import static com.example.huellitasVet.service.ErroresDeNegocio.*;

import com.example.huellitasVet.dto.Solicitudes.Paciente;
import com.example.huellitasVet.dto.Vistas.MascotaDto;
import com.example.huellitasVet.model.Mascota;
import com.example.huellitasVet.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class MascotaServiceImpl implements MascotaService {
    private final MascotaRepository mascotas;
    private final PropietarioRepository propietarios;
    private final CitaRepository citas;

    public List<MascotaDto> buscar(Long propietarioId, String especie, String q) {
        return mascotas.buscar(propietarioId, especie, q).stream().map(MascotaDto::de).toList();
    }

    public MascotaDto buscarPorId(Long id) {
        return MascotaDto.de(buscar(id));
    }

    private Mascota buscar(Long id) {
        return mascotas.findById(id).orElseThrow(() -> ausente("Paciente"));
    }

    public MascotaDto guardar(Long id, Paciente datos) {
        var mascota = id == null ? new Mascota() : buscar(id);
        var propietario =
                propietarios
                        .findById(datos.propietarioId())
                        .orElseThrow(() -> ausente("Propietario"));
        mascota.setNombre(datos.nombre().trim());
        mascota.setEspecie(datos.especie().trim());
        mascota.setRaza(datos.raza());
        mascota.setSexo(datos.sexo());
        mascota.setFechaNacimiento(datos.fechaNacimiento());
        mascota.setPropietario(propietario);
        return MascotaDto.de(mascotas.save(mascota));
    }

    public void eliminar(Long id) {
        if (!citas.buscar(id, null, null, null, "").isEmpty())
            throw conflicto("La mascota tiene citas asociadas.");
        mascotas.delete(buscar(id));
    }
}
