package com.example.huellitasVet.controller;

import com.example.huellitasVet.dto.Solicitudes.Paciente;
import com.example.huellitasVet.dto.Vistas.MascotaDto;
import com.example.huellitasVet.service.MascotaService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mascotas")
@RequiredArgsConstructor
public class MascotaController {
    private final MascotaService mascotas;

    @GetMapping
    public List<MascotaDto> listar(
            @RequestParam(required = false) Long propietarioId,
            @RequestParam(defaultValue = "") String especie,
            @RequestParam(defaultValue = "") String q) {
        return mascotas.buscar(propietarioId, especie, q);
    }

    @GetMapping("/{id}")
    public MascotaDto detalle(@PathVariable Long id) {
        return mascotas.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MascotaDto crear(@Valid @RequestBody Paciente datos) {
        return mascotas.guardar(null, datos);
    }

    @PutMapping("/{id}")
    public MascotaDto editar(@PathVariable Long id, @Valid @RequestBody Paciente datos) {
        return mascotas.guardar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        mascotas.eliminar(id);
    }
}
