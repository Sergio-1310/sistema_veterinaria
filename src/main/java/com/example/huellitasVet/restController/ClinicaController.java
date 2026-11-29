package com.example.huellitasVet.restController;

import com.example.huellitasVet.dto.FichaClinica;
import com.example.huellitasVet.dto.Vistas.Panel;
import com.example.huellitasVet.service.ClinicaService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ClinicaController {
    private final ClinicaService clinica;

    @GetMapping("/historial")
    public List<FichaClinica> historial(
            @RequestParam(required = false) Long mascotaId,
            @RequestParam(defaultValue = "") String q) {
        return clinica.historial(mascotaId, q);
    }

    @GetMapping("/historial/{id}")
    public FichaClinica ficha(@PathVariable Long id) {
        return clinica.ficha(id);
    }

    @GetMapping("/dashboard")
    public Panel dashboard() {
        return clinica.dashboard();
    }
}
