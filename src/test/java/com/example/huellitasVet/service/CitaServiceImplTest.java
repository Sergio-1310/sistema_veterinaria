package com.example.huellitasVet.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.huellitasVet.dto.Solicitudes.*;
import com.example.huellitasVet.model.*;
import com.example.huellitasVet.repository.*;

import jakarta.persistence.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class CitaServiceImplTest {
    @Mock CitaRepository citas;
    @Mock MascotaRepository mascotas;
    @Mock AtencionRepository atenciones;
    @Mock EntityManager entidades;
    private CitaServiceImpl servicio;
    private final LocalDate fecha = LocalDate.of(2026, 11, 29);
    private final LocalTime hora = LocalTime.of(10, 0);

    @BeforeEach
    void preparar() {
        Clock reloj = Clock.fixed(Instant.parse("2026-11-28T15:00:00Z"), ZoneId.of("America/Lima"));
        servicio = new CitaServiceImpl(citas, mascotas, atenciones, entidades, reloj);
    }

    private Turno turno(LocalTime inicio) {
        return new Turno(1L, 2L, fecha, inicio, "Control");
    }

    private void equipo(boolean activo) {
        var mascota = new Mascota();
        mascota.setId(1L);
        when(mascotas.findById(1L)).thenReturn(Optional.of(mascota));
        var vet = new Veterinario();
        vet.setId(2L);
        vet.setActivo(activo);
        when(entidades.find(Veterinario.class, 2L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(vet);
    }

    private void aceptarGuardado() {
        when(citas.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private void horario(Boolean primero, Boolean... siguientes) {
        when(citas.existsByVeterinarioIdAndFechaProgramadaAndHoraProgramadaAndEstadoAndIdNot(
                        2L, fecha, hora, "PROGRAMADA", -1L))
                .thenReturn(primero, siguientes);
    }

    @Test
    void programaHorarioDisponible() {
        equipo(true);
        aceptarGuardado();
        horario(false);
        var cita = servicio.guardar(null, turno(hora));
        assertEquals("PROGRAMADA", cita.estado());
        assertEquals("10:00", cita.hora());
        assertEquals(1L, cita.mascotaId());
        assertEquals(2L, cita.veterinarioId());
        verify(citas).save(any(Cita.class));
    }

    @Test
    void rechazaSegundaReservaDelMismoHorario() {
        equipo(true);
        aceptarGuardado();
        horario(false, true);
        servicio.guardar(null, turno(hora));
        var ex =
                assertThrows(
                        ResponseStatusException.class, () -> servicio.guardar(null, turno(hora)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(citas, times(1)).save(any(Cita.class));
    }

    @Test
    void conflictoNoEscribeEnElRepositorio() {
        equipo(true);
        horario(true);
        assertThrows(ResponseStatusException.class, () -> servicio.guardar(null, turno(hora)));
        verify(citas, never()).save(any(Cita.class));
    }

    @Test
    void permiteOtraHoraDelMismoVeterinario() {
        equipo(true);
        aceptarGuardado();
        assertEquals("10:00", servicio.guardar(null, turno(hora)).hora());
        assertEquals("11:00", servicio.guardar(null, turno(hora.plusHours(1))).hora());
        verify(citas, times(2)).save(any(Cita.class));
    }

    @Test
    void veterinarioInactivoNoRecibeCitas() {
        equipo(false);
        var ex =
                assertThrows(
                        ResponseStatusException.class, () -> servicio.guardar(null, turno(hora)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(citas, never()).save(any(Cita.class));
    }

    @Test
    void citaCanceladaNoSeAtiende() {
        verificarEstadoCerrado("CANCELADA");
    }

    @Test
    void citaAtendidaNoGeneraOtraFicha() {
        verificarEstadoCerrado("ATENDIDA");
    }

    private void verificarEstadoCerrado(String estado) {
        var cita = new Cita();
        cita.setEstado(estado);
        when(citas.paraEditar(3L)).thenReturn(Optional.of(cita));
        var ex =
                assertThrows(
                        ResponseStatusException.class,
                        () ->
                                servicio.atender(
                                        3L,
                                        new Consulta("Control", "Seguimiento", null),
                                        "medico@example.invalid",
                                        true));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals(estado, cita.getEstado());
        verifyNoInteractions(atenciones);
    }
}
