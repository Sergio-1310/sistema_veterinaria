package com.example.huellitasVet.service;

import com.example.huellitasVet.dto.*;
import com.example.huellitasVet.dto.Vistas.Panel;
import com.example.huellitasVet.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClinicaService {
    private final AtencionRepository atenciones;
    private final CitaRepository citas;
    private final MascotaRepository mascotas;

    public List<FichaClinica> historial(Long mascotaId, String q) {
        return atenciones.buscar(mascotaId, q).stream().map(FichaClinica::de).toList();
    }

    public FichaClinica ficha(Long id) {
        return FichaClinica.de(
                atenciones
                        .findById(id)
                        .orElseThrow(() -> ErroresDeNegocio.ausente("Registro clínico")));
    }

    public Panel dashboard() {
        var ahora = LocalDateTime.now();
        return new Panel(
                mascotas.count(),
                citas.countByEstadoAndFechaProgramada("PROGRAMADA", ahora.toLocalDate()),
                citas.countByEstado("PROGRAMADA"),
                citas
                        .proximas(ahora.toLocalDate(), ahora.toLocalTime(), PageRequest.of(0, 6))
                        .stream()
                        .map(ResumenCita::de)
                        .toList());
    }
}
