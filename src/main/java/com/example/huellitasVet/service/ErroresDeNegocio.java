package com.example.huellitasVet.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class ErroresDeNegocio {
    private ErroresDeNegocio() {}

    public static ResponseStatusException ausente(String nombre) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, nombre + " no encontrado.");
    }

    public static ResponseStatusException conflicto(String mensaje) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mensaje);
    }
}
