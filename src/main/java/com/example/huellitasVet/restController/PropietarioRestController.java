package com.example.huellitasVet.restController;

import com.example.huellitasVet.dto.Solicitudes.Persona;
import com.example.huellitasVet.dto.Vistas.PropietarioDto;
import com.example.huellitasVet.service.ErroresDeNegocio;
import com.example.huellitasVet.service.PropietarioService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/propietarios")
public class PropietarioRestController {
    private final PropietarioService propietarios;

    @GetMapping
    public List<PropietarioDto> listar(@RequestParam(defaultValue = "") String buscar) {
        return propietarios.buscar(buscar).stream().map(PropietarioDto::de).toList();
    }

    @GetMapping("/{id}")
    public PropietarioDto detalle(@PathVariable Long id) {
        return propietarios
                .obtenerPorId(id)
                .map(PropietarioDto::de)
                .orElseThrow(() -> ErroresDeNegocio.ausente("Propietario"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PropietarioDto crear(@Valid @RequestBody Persona datos) {
        return propietarios.guardar(null, datos);
    }

    @PutMapping("/{id}")
    public PropietarioDto editar(@PathVariable Long id, @Valid @RequestBody Persona datos) {
        return propietarios.guardar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        propietarios.eliminar(id);
    }
}
