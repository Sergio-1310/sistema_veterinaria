package com.example.huellitasVet.restController;

import com.example.huellitasVet.dto.Solicitudes.*;
import com.example.huellitasVet.dto.Vistas.VeterinarioDto;
import com.example.huellitasVet.service.VeterinarioService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/veterinarios")
public class VeterinarioRestController {
    private final VeterinarioService veterinarios;

    @GetMapping
    public List<VeterinarioDto> listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Boolean activo) {
        return veterinarios.buscar(q).stream()
                .filter(v -> activo == null || activo.equals(v.getActivo()))
                .map(VeterinarioDto::de)
                .toList();
    }

    @GetMapping("/{id}")
    public VeterinarioDto detalle(@PathVariable Long id) {
        return VeterinarioDto.de(veterinarios.buscarPorId(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VeterinarioDto crear(@Valid @RequestBody Medico datos) {
        return veterinarios.guardar(null, datos);
    }

    @PutMapping("/{id}")
    public VeterinarioDto editar(@PathVariable Long id, @Valid @RequestBody Medico datos) {
        return veterinarios.guardar(id, datos);
    }

    @PatchMapping("/{id}/activo")
    public VeterinarioDto activar(@PathVariable Long id, @Valid @RequestBody Activacion datos) {
        return veterinarios.activar(id, datos.activo());
    }
}
