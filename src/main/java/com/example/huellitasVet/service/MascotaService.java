package com.example.huellitasVet.service;

import com.example.huellitasVet.dto.Solicitudes.Paciente;
import com.example.huellitasVet.dto.Vistas.MascotaDto;

import java.util.List;

public interface MascotaService {
    List<MascotaDto> buscar(Long propietarioId, String especie, String q);

    MascotaDto buscarPorId(Long id);

    MascotaDto guardar(Long id, Paciente datos);

    void eliminar(Long id);
}
