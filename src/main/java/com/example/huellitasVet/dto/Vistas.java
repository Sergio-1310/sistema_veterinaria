package com.example.huellitasVet.dto;

import com.example.huellitasVet.model.*;

import java.time.LocalDate;

public final class Vistas {
    private Vistas() {}

    public record SesionIniciada(String token, Perfil usuario) {}

    public record Panel(
            long mascotas, long hoy, long pendientes, java.util.List<ResumenCita> proximas) {}

    public record Perfil(Long id, String nombre, String email, String rol, Boolean activo) {
        public static Perfil de(Usuario u) {
            return new Perfil(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.getActivo());
        }
    }

    public record PropietarioDto(
            Long id, String nombres, String apellidos, String telefono, String correo) {
        public static PropietarioDto de(Propietario p) {
            return new PropietarioDto(
                    p.getId(), p.getNombres(), p.getApellidos(), p.getTelefono(), p.getCorreo());
        }
    }

    public record VeterinarioDto(
            Long id,
            String nombres,
            String apellidos,
            String especialidad,
            String telefono,
            String correo,
            Boolean activo,
            String iniciales,
            String nombreCompletoConTitulo) {
        public static VeterinarioDto de(Veterinario v) {
            return new VeterinarioDto(
                    v.getId(),
                    v.getNombres(),
                    v.getApellidos(),
                    v.getEspecialidad(),
                    v.getTelefono(),
                    v.getCorreo(),
                    v.getActivo(),
                    v.getIniciales(),
                    v.getNombreCompletoConTitulo());
        }
    }

    public record MascotaDto(
            Long id,
            String nombre,
            String especie,
            String raza,
            Integer edad,
            String nombrePropietario,
            LocalDate fechaNacimiento,
            String sexo,
            Long propietarioId,
            String propietarioNombre) {
        public static MascotaDto de(Mascota m) {
            return new MascotaDto(
                    m.getId(),
                    m.getNombre(),
                    m.getEspecie(),
                    m.getRaza(),
                    m.getEdad(),
                    m.getNombrePropietario(),
                    m.getFechaNacimiento(),
                    m.getSexo(),
                    m.getPropietarioId(),
                    m.getPropietarioNombre());
        }
    }
}
