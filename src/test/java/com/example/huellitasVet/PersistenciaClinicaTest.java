package com.example.huellitasVet;

import static org.junit.jupiter.api.Assertions.*;

import com.example.huellitasVet.dto.Solicitudes.*;
import com.example.huellitasVet.model.*;
import com.example.huellitasVet.repository.*;
import com.example.huellitasVet.service.CitaService;

import jakarta.persistence.EntityManagerFactory;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.*;
import java.util.*;

@SpringBootTest(
        properties = {
            "spring.datasource.url=jdbc:h2:mem:persistencia;MODE=MySQL",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.jpa.hibernate.ddl-auto=create-drop"
        })
class PersistenciaClinicaTest {
    @Autowired CitaService servicio;
    @Autowired CitaRepository citas;
    @Autowired MascotaRepository mascotas;
    @Autowired PropietarioRepository propietarios;
    @Autowired VeterinarioRepository veterinarios;
    @Autowired EntityManagerFactory jpa;
    @Autowired TransactionTemplate transaccion;
    @Autowired JdbcTemplate sql;
    private Propietario propietario;
    private Mascota luna;
    private Veterinario vet;
    private final LocalDate fecha = LocalDate.now().plusDays(7);
    private final Consulta consulta =
            new Consulta("Control normal", "Seguimiento", "Sin incidencias");

    @DynamicPropertySource
    static void clave(DynamicPropertyRegistry props) {
        var clave =
                io.jsonwebtoken.security.Keys.secretKeyFor(
                        io.jsonwebtoken.SignatureAlgorithm.HS256);
        props.add("app.jwt.secret", () -> Base64.getEncoder().encodeToString(clave.getEncoded()));
    }

    @BeforeEach
    void preparar() {
        propietario = new Propietario();
        propietario.setNombres("Ana");
        propietario.setApellidos("Ejemplo");
        propietario.setCorreo(UUID.randomUUID() + "@example.invalid");
        propietario.setTelefono("999111222");
        propietarios.save(propietario);
        luna = nuevoPaciente("Luna", "Gato", propietario);
        vet =
                Veterinario.builder()
                        .nombres("Sol")
                        .apellidos("Médica")
                        .activo(true)
                        .correo(UUID.randomUUID() + "@example.invalid")
                        .build();
        veterinarios.save(vet);
    }

    private Mascota nuevoPaciente(String nombre, String especie, Propietario dueno) {
        var m = new Mascota();
        m.setNombre(nombre);
        m.setEspecie(especie);
        m.setPropietario(dueno);
        return mascotas.save(m);
    }

    private long programar(LocalDate dia, int hora) {
        return servicio.guardar(
                        null,
                        new Turno(luna.getId(), vet.getId(), dia, LocalTime.of(hora, 0), "Control"))
                .id();
    }

    private long fichas(long id) {
        return sql.queryForObject(
                "SELECT COUNT(*) FROM atenciones WHERE cita_id=?", Long.class, id);
    }

    private String estado(long id) {
        return sql.queryForObject("SELECT estado FROM cita WHERE id=?", String.class, id);
    }

    @Test
    void citasFiltraRelacionFechaEstadoTextoYOrdena() {
        long tarde = programar(fecha, 15),
                manana = programar(fecha, 9),
                otraFecha = programar(fecha.plusDays(1), 9);
        long cancelada = programar(fecha, 12);
        servicio.cancelar(cancelada);
        var seleccion = citas.buscar(luna.getId(), vet.getId(), fecha, "PROGRAMADA", "sOL");
        assertEquals(List.of(manana, tarde), seleccion.stream().map(Cita::getId).toList());
        var carga = jpa.getPersistenceUnitUtil();
        assertTrue(carga.isLoaded(seleccion.get(0), "mascota"));
        assertTrue(carga.isLoaded(seleccion.get(0), "veterinario"));
        assertTrue(citas.buscar(luna.getId(), -1L, fecha, null, "").isEmpty());
        assertTrue(citas.buscar(-1L, vet.getId(), fecha, null, "").isEmpty());
        assertTrue(citas.buscar(luna.getId(), null, null, null, "sin coincidencia").isEmpty());
        assertEquals(otraFecha, citas.buscar(luna.getId(), null, null, null, "").get(0).getId());
    }

    @Test
    void mascotasFiltraPropietarioEspecieNombreYOrdena() {
        var luz = nuevoPaciente("Luz", "Gato", propietario);
        nuevoPaciente("Lucho", "Perro", propietario);
        nuevoPaciente("Milo", "Gato", propietario);
        var seleccion = mascotas.buscar(propietario.getId(), "gAtO", "LU");
        assertEquals(
                List.of(luna.getId(), luz.getId()),
                seleccion.stream().map(Mascota::getId).toList());
        assertTrue(jpa.getPersistenceUnitUtil().isLoaded(seleccion.get(0), "propietario"));
        assertEquals("Ana", seleccion.get(0).getPropietario().getNombres());
        assertTrue(mascotas.buscar(-1L, "", "").isEmpty());
    }

    @Test
    void atencionConfirmaEstadoYRestriccionUnica() {
        long id = programar(fecha, 10);
        var ficha = servicio.atender(id, consulta, vet.getCorreo(), false);
        assertEquals(id, ficha.cita().id());
        assertEquals(1L, fichas(id));
        assertEquals("ATENDIDA", estado(id));
        assertThrows(
                DataIntegrityViolationException.class,
                () ->
                        sql.update(
                                "INSERT INTO atenciones (cita_id,fecha,diagnostico,tratamiento)"
                                        + " VALUES (?,CURRENT_DATE,'Control','Control')",
                                id));
        assertEquals(1L, fichas(id));
    }

    @Test
    void falloPosteriorAlFlushRevierteFichaYCita() {
        long id = programar(fecha, 10);
        assertThrows(
                IllegalStateException.class,
                () ->
                        transaccion.executeWithoutResult(
                                tx -> {
                                    servicio.atender(id, consulta, vet.getCorreo(), false);
                                    assertEquals(1L, fichas(id));
                                    assertEquals("ATENDIDA", estado(id));
                                    throw new IllegalStateException(
                                            "Interrupción de la transacción de prueba");
                                }));
        assertEquals(0L, fichas(id));
        assertEquals("PROGRAMADA", estado(id));
    }

    @Test
    void falloDeInsercionDentroDelServicioRevierteElEstado() {
        long id = programar(fecha, 13);
        var largo = new Consulta("x".repeat(2001), "Seguimiento", null);
        assertThrows(
                DataIntegrityViolationException.class,
                () -> servicio.atender(id, largo, vet.getCorreo(), false));
        assertEquals(0L, fichas(id));
        assertEquals("PROGRAMADA", estado(id));
    }
}
